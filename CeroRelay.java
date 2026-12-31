package gg.cero.client;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.BiConsumer;

/** Tiny MQTT 3.1.1 client (QoS 0), enough to swap small status messages through a public broker. */
public final class CeroRelay implements Closeable {
    private final Socket socket = new Socket();
    private final DataOutputStream out;
    private volatile boolean closed;

    public CeroRelay(String host, int port, String clientId, BiConsumer<String, String> onMessage) throws IOException {
        socket.connect(new InetSocketAddress(host, port), 8000);
        out = new DataOutputStream(socket.getOutputStream());
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        text(body, "MQTT");
        body.write(4);      // protocol 3.1.1
        body.write(2);      // clean session
        body.write(0);
        body.write(60);     // keep alive
        text(body, clientId);
        send(0x10, body);
        DataInputStream in = new DataInputStream(socket.getInputStream());
        Thread reader = new Thread(() -> read(in, onMessage), "ruby-relay");
        reader.setDaemon(true);
        reader.start();
    }

    public boolean alive() { return !closed; }

    public void subscribe(String topic) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(0);
        body.write(1);
        text(body, topic);
        body.write(0);
        send(0x82, body);
    }

    public void publish(String topic, String message) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        text(body, topic);
        body.write(message.getBytes(StandardCharsets.UTF_8));
        send(0x30, body);
    }

    public void ping() throws IOException { send(0xC0, new ByteArrayOutputStream()); }

    private static void text(ByteArrayOutputStream to, String s) throws IOException {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        to.write(b.length >> 8);
        to.write(b.length & 255);
        to.write(b);
    }

    private synchronized void send(int type, ByteArrayOutputStream body) throws IOException {
        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        packet.write(type);
        int length = body.size();
        do {
            int digit = length % 128;
            length /= 128;
            packet.write(length > 0 ? digit | 128 : digit);
        } while (length > 0);
        body.writeTo(packet);
        out.write(packet.toByteArray());
        out.flush();
    }

    private void read(DataInputStream in, BiConsumer<String, String> onMessage) {
        try {
            while (!closed) {
                int type = in.readUnsignedByte();
                int length = 0, shift = 0, digit;
                do {
                    digit = in.readUnsignedByte();
                    length |= (digit & 127) << shift;
                    shift += 7;
                } while ((digit & 128) != 0 && shift < 28);
                if (length > 4096) throw new IOException("oversized packet");
                byte[] data = in.readNBytes(length);
                if ((type & 0xF0) != 0x30 || data.length < 2) continue;
                int n = (data[0] & 255) << 8 | data[1] & 255;
                if (n + 2 > data.length) continue;
                onMessage.accept(new String(data, 2, n, StandardCharsets.UTF_8),
                        new String(data, 2 + n, data.length - 2 - n, StandardCharsets.UTF_8));
            }
        } catch (IOException | RuntimeException ignored) {
        } finally {
            close();
        }
    }

    @Override
    public void close() {
        closed = true;
        try { socket.close(); } catch (IOException ignored) {}
    }
}
