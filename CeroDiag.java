package gg.cero.client;

/** Set by the game hooks the first time they run, shown at the bottom of the menu. */
public final class CeroDiag {
    public static boolean emote, skin, zoom, freelook;
    private CeroDiag() {}
    public static String line() {
        return "6.0  ran: emote " + mark(emote) + "  skin " + mark(skin) + "  zoom " + mark(zoom) + "  freelook " + mark(freelook);
    }
    private static String mark(boolean b) { return b ? "YES" : "-"; }
}
