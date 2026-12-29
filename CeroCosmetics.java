package gg.cero.client;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/** Cosmetic catalogue. Units are model pixels; negative Y is up, negative Z is the face. */
public final class CeroCosmetics {
    public static final String[] HEAD = {"NONE", "SANTA", "ELF", "REINDEER", "CROWN", "HALO", "TOP HAT", "CAT EARS", "BUNNY EARS", "DEVIL HORNS", "WIZARD", "PARTY", "HEADPHONES"};
    public static final String[] FACE = {"NONE", "RED NOSE", "SHADES", "MUSTACHE", "BEARD"};
    public static final String[] BACK = {"NONE", "RUBY WINGS", "ANGEL WINGS", "DRAGON WINGS", "BUTTERFLY", "CAPE", "BACKPACK", "JETPACK"};
    public static final String[] EXTRA = {"NONE", "SCARF", "BOW TIE", "TAIL"};
    public static final String[] COLOR_NAMES = {"ORIGINAL", "RED", "ORANGE", "GOLD", "GREEN", "CYAN", "BLUE", "PURPLE", "PINK"};
    private static final int R = 0xFFE3193A, O = 0xFFFF8A1F, Y = 0xFFFFC83D, G = 0xFF2FB457, CY = 0xFF2FD6E8,
            BL = 0xFF3D6BFF, PU = 0xFF9B4DFF, PK = 0xFFFF77B7, W = 0xFFF7F7F7, BR = 0xFF8A5228, TAN = 0xFFD6A878;
    private static final int[] TINTS = {0, R, O, Y, G, CY, BL, PU, PK};

    private static MatrixStack m;
    private static OrderedRenderCommandQueue q;
    private static int light;

    private static int t(int original) { return CeroConfig.cosmeticColor == 0 ? original : TINTS[CeroConfig.cosmeticColor]; }
    private static void b(float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        CeroCosmeticsFeature.box(m, q, light, x0, y0, z0, x1, y1, z1, color);
    }
    private static void wing(int side, float a, int edge, int main, float[] lengths) {
        m.push();
        m.translate(side * 1.5F / 16F, 2F / 16F, 2.6F / 16F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * (28F + a * 12F)));
        for (int i = 0; i < lengths.length; i++) {
            float x = side * i * 3F, top = -i * 1.2F;
            b(x, top, 0F, x + side * 3F, top + 3F, 1F, edge);
            b(x, top + 3F, 0.2F, x + side * 2.8F, top + lengths[i], 0.8F, main);
        }
        m.pop();
    }

    static void head(int id, MatrixStack matrices, OrderedRenderCommandQueue queue, int lightLevel) {
        m = matrices; q = queue; light = lightLevel;
        switch (id) {
            case 1 -> { b(-4.8F,-9.5F,-4.8F,4.8F,-8F,4.8F,W);b(-4F,-11.5F,-4F,4F,-9.5F,4F,t(R));b(-2.5F,-13.5F,-2F,3F,-11.5F,3.5F,t(R));b(1F,-15F,1F,5F,-13F,4.5F,t(R));b(4F,-14F,2F,6.5F,-11.5F,5F,W); }
            case 2 -> { b(-4.8F,-9.5F,-4.8F,4.8F,-8F,4.8F,R);b(-4F,-11.5F,-4F,4F,-9.5F,4F,t(G));b(-3F,-13.5F,-3F,3F,-11.5F,3F,t(G));b(-2F,-15.5F,-1F,2F,-13.5F,3F,t(G));b(-1F,-17.5F,1F,1F,-15.5F,3F,Y);b(4F,-4.5F,-1F,5.5F,-2.5F,1F,TAN);b(-5.5F,-4.5F,-1F,-4F,-2.5F,1F,TAN);b(5F,-5.5F,-0.5F,6.5F,-4F,0.5F,TAN);b(-6.5F,-5.5F,-0.5F,-5F,-4F,0.5F,TAN); }
            case 3 -> { b(4F,-7.5F,-1F,7F,-5.5F,0.5F,t(BR));b(-7F,-7.5F,-1F,-4F,-5.5F,0.5F,t(BR));b(2F,-12F,-0.5F,3F,-8F,0.5F,TAN);b(-3F,-12F,-0.5F,-2F,-8F,0.5F,TAN);b(3F,-11F,-0.5F,5F,-10F,0.5F,TAN);b(-5F,-11F,-0.5F,-3F,-10F,0.5F,TAN);b(4F,-13F,-0.5F,5F,-11F,0.5F,TAN);b(-5F,-13F,-0.5F,-4F,-11F,0.5F,TAN); }
            case 4 -> { b(-4.5F,-10F,-4.5F,4.5F,-8F,4.5F,t(Y));b(3F,-12F,3F,4.5F,-10F,4.5F,t(Y));b(-4.5F,-12F,3F,-3F,-10F,4.5F,t(Y));b(3F,-12F,-4.5F,4.5F,-10F,-3F,t(Y));b(-4.5F,-12F,-4.5F,-3F,-10F,-3F,t(Y));b(-1F,-12F,-4.7F,1F,-10F,-3.5F,R); }
            case 5 -> { b(-4F,-12F,-4F,4F,-11F,-3F,t(Y));b(-4F,-12F,3F,4F,-11F,4F,t(Y));b(3F,-12F,-3F,4F,-11F,3F,t(Y));b(-4F,-12F,-3F,-3F,-11F,3F,t(Y)); }
            case 6 -> { b(-6F,-9F,-6F,6F,-8F,6F,t(PU));b(-3.5F,-15F,-3.5F,3.5F,-9F,3.5F,t(PU));b(-3.7F,-11F,-3.7F,3.7F,-10F,3.7F,Y); }
            case 7 -> { b(1.5F,-10F,-1F,4.5F,-8F,1F,t(O));b(-4.5F,-10F,-1F,-1.5F,-8F,1F,t(O));b(2.5F,-11.5F,-1F,4F,-10F,1F,t(O));b(-4F,-11.5F,-1F,-2.5F,-10F,1F,t(O));b(2.3F,-10F,-1.2F,3.7F,-8.5F,-1F,PK);b(-3.7F,-10F,-1.2F,-2.3F,-8.5F,-1F,PK); }
            case 8 -> { b(1F,-15F,-0.5F,3.5F,-8F,1F,t(W));b(-3.5F,-15F,-0.5F,-1F,-8F,1F,t(W));b(1.7F,-14F,-0.7F,2.8F,-9F,-0.5F,PK);b(-2.8F,-14F,-0.7F,-1.7F,-9F,-0.5F,PK); }
            case 9 -> { b(2.5F,-10F,-3F,4F,-8F,-1.5F,t(R));b(-4F,-10F,-3F,-2.5F,-8F,-1.5F,t(R));b(3.5F,-12F,-3F,4.5F,-10F,-1.5F,t(R));b(-4.5F,-12F,-3F,-3.5F,-10F,-1.5F,t(R)); }
            case 10 -> { b(-6F,-9F,-6F,6F,-8F,6F,t(BL));b(-4F,-12F,-4F,4F,-9F,4F,t(BL));b(-3F,-15F,-2F,3F,-12F,4F,t(BL));b(-1.5F,-18F,1F,1.5F,-15F,4F,t(BL));b(-1F,-12F,-4.2F,1F,-10F,-4F,Y); }
            case 11 -> { b(-3F,-10F,-3F,3F,-8F,3F,t(PK));b(-2F,-12F,-2F,2F,-10F,2F,Y);b(-1F,-14F,-1F,1F,-12F,1F,t(PK));b(-0.8F,-15.5F,-0.8F,0.8F,-14F,0.8F,CY); }
            case 12 -> { b(-5F,-9.5F,-1F,5F,-8.5F,1F,t(CY));b(4.3F,-9F,-1F,5F,-5F,1F,t(CY));b(-5F,-9F,-1F,-4.3F,-5F,1F,t(CY));b(4F,-5.5F,-2F,6F,-2F,2F,t(CY));b(-6F,-5.5F,-2F,-4F,-2F,2F,t(CY)); }
            default -> {}
        }
    }
    static void face(int id, MatrixStack matrices, OrderedRenderCommandQueue queue, int lightLevel) {
        m = matrices; q = queue; light = lightLevel;
        switch (id) {
            case 1 -> { b(-1F,-3.5F,-5.6F,1F,-1.5F,-4F,t(R)); }
            case 2 -> { b(0.5F,-5F,-4.6F,3.5F,-3F,-4.1F,t(PU));b(-3.5F,-5F,-4.6F,-0.5F,-3F,-4.1F,t(PU));b(-0.5F,-4.5F,-4.5F,0.5F,-4F,-4.1F,Y);b(3.5F,-4.5F,-4.5F,4.3F,-4F,0F,Y);b(-4.3F,-4.5F,-4.5F,-3.5F,-4F,0F,Y); }
            case 3 -> { b(-2F,-2.5F,-4.7F,2F,-1.5F,-4F,t(BR));b(2F,-2F,-4.7F,3F,-1F,-4F,t(BR));b(-3F,-2F,-4.7F,-2F,-1F,-4F,t(BR)); }
            case 4 -> { b(-3F,-2F,-4.8F,3F,1F,-4F,t(W));b(-2F,1F,-4.8F,2F,3F,-4F,t(W)); }
            default -> {}
        }
    }
    static void back(int id, MatrixStack matrices, OrderedRenderCommandQueue queue, int lightLevel, float a) {
        m = matrices; q = queue; light = lightLevel;
        switch (id) {
            case 1 -> { for(int s=-1;s<=1;s+=2)wing(s,a,0xFF7A0C20,t(R),new float[]{13F,12F,10F,8F,5F}); }
            case 2 -> { for(int s=-1;s<=1;s+=2)wing(s,a,0xFFFFE9A8,t(W),new float[]{10F,13F,15F,11F,7F}); }
            case 3 -> { for(int s=-1;s<=1;s+=2)wing(s,a,0xFF3B1F66,t(PU),new float[]{16F,7F,14F,6F,11F}); }
            case 4 -> { for(int s=-1;s<=1;s+=2)wing(s,a,0xFFFF4FA3,t(O),new float[]{6F,12F,9F,13F}); }
            case 5 -> { b(-4.5F,0F,2.2F,4.5F,15F,3F,t(BL));b(-4.6F,0F,2.1F,4.6F,1.2F,3.1F,Y);b(-1.5F,4F,3F,1.5F,7F,3.2F,Y); }
            case 6 -> { b(-3.5F,1F,2F,3.5F,10F,5.5F,t(G));b(-2.5F,6F,5.5F,2.5F,9F,6.5F,t(BR));b(-1F,6F,6.5F,1F,7F,6.8F,Y); }
            case 7 -> { b(0.5F,1F,2F,3.5F,10F,5F,t(CY));b(-3.5F,1F,2F,-0.5F,10F,5F,t(CY));b(1F,10F,2.5F,3F,11.5F,4.5F,PU);b(-3F,10F,2.5F,-1F,11.5F,4.5F,PU);float f=13F+a*1.5F;b(-3F,11.5F,2.8F,-1F,f,4.2F,O);b(1F,11.5F,2.8F,3F,f,4.2F,Y); }
            default -> {}
        }
    }
    static void extra(int id, MatrixStack matrices, OrderedRenderCommandQueue queue, int lightLevel, float a) {
        m = matrices; q = queue; light = lightLevel;
        switch (id) {
            case 1 -> { b(-4.6F,-0.5F,-2.8F,4.6F,1.8F,2.8F,t(R));b(1F,1.8F,-3F,3F,8F,-2.3F,t(R));b(1F,8F,-3F,3F,9F,-2.3F,W); }
            case 2 -> { b(0.5F,0.5F,-2.8F,3F,2.8F,-2F,t(PK));b(-3F,0.5F,-2.8F,-0.5F,2.8F,-2F,t(PK));b(-0.5F,1F,-3F,0.5F,2.3F,-2F,Y); }
            case 3 -> { for(int i=0;i<7;i++){float z=2F+i*1.4F,x=a*i*0.45F,y=10F-i*i*0.15F;b(x-1F,y-1F,z,x+1F,y+1F,z+1.6F,i>4?W:t(O));} }
            default -> {}
        }
    }
}
