package gg.cero.client;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Cosmetic catalogue. Units are model pixels; negative Y is up, negative Z is the face. */
public final class CeroCosmetics {
    public static final String[] HEAD = {"NONE", "SANTA", "ELF", "REINDEER", "CROWN", "HALO", "TOP HAT", "CAT EARS", "BUNNY EARS", "DEVIL HORNS", "WIZARD", "PARTY", "HEADPHONES", "PIRATE", "CHEF", "NINJA BAND", "MOHAWK", "SAMURAI", "UNICORN", "FLOWERS", "PINK BOW", "TIARA", "HEART CLIPS", "PIGTAILS", "FROG HAT", "WITCH HAT"};
    public static final String[] FACE = {"NONE", "RED NOSE", "SHADES", "MUSTACHE", "BEARD", "NINJA MASK", "EYEPATCH", "VISOR", "BLUSH", "HEART SHADES"};
    public static final String[] BACK = {"NONE", "RUBY WINGS", "ANGEL WINGS", "DRAGON WINGS", "BUTTERFLY", "CAPE", "BACKPACK", "JETPACK", "KATANAS", "DEMON WINGS", "SHIELD", "PHOENIX", "RUBY ORBIT", "FAIRY WINGS", "BUTTERFLY", "BIG BOW", "ANGEL WINGS"};
    public static final String[] EXTRA = {"NONE", "SCARF", "BOW TIE", "TAIL", "SHOULDER PADS", "BELT", "CHAIN", "PET SLIME", "AURA", "SKIRT", "NECKLACE", "PURSE"};
    public static final String[] COLOR_NAMES = {"ORIGINAL", "RED", "ORANGE", "GOLD", "GREEN", "CYAN", "BLUE", "PURPLE", "PINK"};
    private static final int R = 0xFFE3193A, O = 0xFFFF8A1F, Y = 0xFFFFC83D, G = 0xFF2FB457, CY = 0xFF2FD6E8,
            BL = 0xFF3D6BFF, PU = 0xFF9B4DFF, PK = 0xFFFF77B7, W = 0xFFF7F7F7, BR = 0xFF8A5228, TAN = 0xFFD6A878;
    private static final int[] TINTS = {0, R, O, Y, G, CY, BL, PU, PK};

    private static MatrixStack m;
    private static OrderedRenderCommandQueue q;
    private static int light;
    static float time, speed;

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
        float wiggle = CeroConfig.animations ? MathHelper.sin(time * 0.16F) : 0F;
        m.push();
        if (id == 5) { // halo floats and turns
            m.translate(0F, wiggle * 0.6F / 16F, 0F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(CeroConfig.animations ? time * 3F : 0F));
        } else if (id == 4 || id == 11) {
            m.translate(0F, wiggle * 0.25F / 16F, 0F);
        } else if (id == 6 || id == 10 || id == 1 || id == 2) { // hats sway with your steps
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wiggle * (1.5F + speed * 5F)));
        } else if (id == 7 || id == 8 || id == 3) { // ears bounce
            m.translate(0F, Math.abs(MathHelper.sin(time * 0.3F)) * -(0.2F + speed) / 16F, 0F);
        }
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
            case 13 -> { b(-6F,-9F,-5F,6F,-8F,5F,0xFF18141A);b(-4F,-13F,-4F,4F,-9F,4F,0xFF18141A);b(-1.5F,-12F,-4.2F,1.5F,-10F,-4F,W); }
            case 14 -> { b(-4F,-11F,-4F,4F,-8F,4F,W);b(-5F,-15F,-5F,5F,-11F,5F,W); }
            case 15 -> { b(-4.6F,-7F,-4.6F,4.6F,-5.8F,4.6F,t(R));b(1F,-7F,4.6F,2.2F,-1F,5.4F,t(R));b(-2.2F,-7F,4.6F,-1F,-2F,5.4F,t(R)); }
            case 16 -> { for(int i=0;i<5;i++)b(-0.8F,-12F+Math.abs(i-2)*0.7F,-4F+i*1.7F,0.8F,-8F,-2.6F+i*1.7F,t(R)); }
            case 17 -> { b(-4.7F,-10F,-4.7F,4.7F,-8F,4.7F,t(0xFF8E0A14));b(-5.5F,-8F,2F,5.5F,-3F,5.5F,t(0xFF8E0A14));b(-4F,-14F,-5F,-2.5F,-9.5F,-4.6F,Y);b(2.5F,-14F,-5F,4F,-9.5F,-4.6F,Y); }
            case 18 -> { for(int i=0;i<5;i++){float r=1F-i*0.17F;b(-r,-9.5F-i*1.4F,-4F,r,-8F-i*1.4F,-2.5F,i%2==0?W:Y);} }
            case 19 -> { for(int i=-2;i<=2;i++){b(i*1.9F-0.8F,-9.4F,-4.8F,i*1.9F+0.8F,-7.8F,-4F,(i&1)==0?t(R):W);b(i*1.9F-0.3F,-8.9F,-5F,i*1.9F+0.3F,-8.3F,-4.8F,Y);} }
            case 20 -> { for(int w=-1;w<=1;w+=2){b(w*1F,-11F,-3F,w*4F,-8F,-1.5F,0xFFFF5FA8);b(w*3F,-12F,-3F,w*5F,-9F,-1.5F,0xFFFFB6D5);}b(-1F,-10.5F,-3.3F,1F,-8.5F,-1.3F,0xFFFF5FA8); }
            case 21 -> { b(-4.6F,-9F,-4.6F,4.6F,-8F,-4F,0xFFFFD24A);for(int i=-2;i<=2;i++){float t2=-10F-(2-Math.abs(i));b(i*1.8F-0.4F,t2,-4.6F,i*1.8F+0.4F,-9F,-4F,0xFFFFD24A);}b(-0.6F,-11.2F,-4.8F,0.6F,-10F,-4.6F,0xFFFF5FA8); }
            case 22 -> { for(int w=-1;w<=1;w+=2){float x=w*2.6F;b(x-1.4F,-9.6F,-4.8F,x-0.2F,-8.4F,-4.1F,0xFFFF5FA8);b(x+0.2F,-9.6F,-4.8F,x+1.4F,-8.4F,-4.1F,0xFFFF5FA8);b(x-0.8F,-8.6F,-4.8F,x+0.8F,-7.6F,-4.1F,0xFFFF5FA8);} }
            case 23 -> { for(int w=-1;w<=1;w+=2){b(w*4.6F,-6F,0F,w*7F,-4.5F,2.5F,0xFFFF5FA8);b(w*5F,-4.5F,0.3F,w*7.2F,3F,2.2F,0xFF6B3A22);} }
            case 24 -> { b(-4.7F,-10F,-4.7F,4.7F,-8F,4.7F,0xFF4FB84A);for(int w=-1;w<=1;w+=2){b(w*1.5F,-13F,-3F,w*4F,-10F,-0.5F,0xFF4FB84A);b(w*2.1F,-12.2F,-3.2F,w*3.4F,-10.9F,-3F,0xFF101010);} }
            case 25 -> { b(-7F,-9F,-7F,7F,-8F,7F,0xFF2A1438);b(-4F,-12F,-4F,4F,-9F,4F,0xFF2A1438);b(-2.5F,-15F,-2F,2.5F,-12F,3F,0xFF2A1438);b(-1F,-18F,0F,1.5F,-15F,3F,0xFF2A1438);b(-4.1F,-10F,-4.1F,4.1F,-9F,4.1F,0xFFFFD24A); }
            default -> {}
        }
        m.pop();
    }
    static void face(int id, MatrixStack matrices, OrderedRenderCommandQueue queue, int lightLevel) {
        m = matrices; q = queue; light = lightLevel;
        switch (id) {
            case 1 -> { b(-1F,-3.5F,-5.6F,1F,-1.5F,-4F,t(R)); }
            case 2 -> { b(0.5F,-5F,-4.6F,3.5F,-3F,-4.1F,t(PU));b(-3.5F,-5F,-4.6F,-0.5F,-3F,-4.1F,t(PU));b(-0.5F,-4.5F,-4.5F,0.5F,-4F,-4.1F,Y);b(3.5F,-4.5F,-4.5F,4.3F,-4F,0F,Y);b(-4.3F,-4.5F,-4.5F,-3.5F,-4F,0F,Y); }
            case 3 -> { b(-2F,-2.5F,-4.7F,2F,-1.5F,-4F,t(BR));b(2F,-2F,-4.7F,3F,-1F,-4F,t(BR));b(-3F,-2F,-4.7F,-2F,-1F,-4F,t(BR)); }
            case 4 -> { b(-3F,-2F,-4.8F,3F,1F,-4F,t(W));b(-2F,1F,-4.8F,2F,3F,-4F,t(W)); }
            case 5 -> { b(-4.4F,-3.5F,-4.6F,4.4F,0.2F,-4.1F,t(0xFF18141A)); }
            case 6 -> { b(0.5F,-5F,-4.6F,3.5F,-3F,-4.1F,0xFF18141A);b(-4.4F,-6F,-4.4F,4.4F,-5.4F,-4.1F,0xFF18141A); }
            case 7 -> { b(-4.5F,-5.2F,-4.8F,4.5F,-3.2F,-4.1F,t(R)); }
            case 8 -> { for(int w=-1;w<=1;w+=2)b(w*1.8F,-2.8F,-4.3F,w*3.6F,-1.8F,-4.1F,0xFFFFB6D5); }
            case 9 -> { for(int w=-1;w<=1;w+=2){float x=w*2F;b(x-1.6F,-5F,-4.7F,x-0.1F,-3.6F,-4.2F,0xFFFF5FA8);b(x+0.1F,-5F,-4.7F,x+1.6F,-3.6F,-4.2F,0xFFFF5FA8);b(x-0.9F,-3.7F,-4.7F,x+0.9F,-2.8F,-4.2F,0xFFFF5FA8);}b(-0.5F,-4.6F,-4.6F,0.5F,-4.1F,-4.2F,0xFFFFD24A); }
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
            case 5 -> { m.push(); m.translate(0F, 0F, 2.2F / 16F);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(4F + speed * 55F + (CeroConfig.animations ? MathHelper.sin(time * 0.2F) * 3F : 0F)));
                b(-4.5F,0F,0F,4.5F,15F,0.8F,t(BL));b(-4.6F,0F,-0.1F,4.6F,1.2F,0.9F,Y);b(-1.5F,4F,0.8F,1.5F,7F,1F,Y); m.pop(); }
            case 6 -> { b(-3.5F,1F,2F,3.5F,10F,5.5F,t(G));b(-2.5F,6F,5.5F,2.5F,9F,6.5F,t(BR));b(-1F,6F,6.5F,1F,7F,6.8F,Y); }
            case 7 -> { b(0.5F,1F,2F,3.5F,10F,5F,t(CY));b(-3.5F,1F,2F,-0.5F,10F,5F,t(CY));b(1F,10F,2.5F,3F,11.5F,4.5F,PU);b(-3F,10F,2.5F,-1F,11.5F,4.5F,PU);float f=13F+a*1.5F;b(-3F,11.5F,2.8F,-1F,f,4.2F,O);b(1F,11.5F,2.8F,3F,f,4.2F,Y); }
            case 8 -> { for(int i=0;i<12;i++){float y=i*1.1F-1F,x=-6F+i;b(x,y,2.5F,x+1.2F,y+1.2F,3.3F,i<4?0xFF18141A:W);b(-x-1.2F,y,3.4F,-x,y+1.2F,4.2F,i<4?t(R):W);} }
            case 9 -> { for(int w=-1;w<=1;w+=2)wing(w,a,0xFF120508,t(0xFF9A0A12),new float[]{15F,9F,16F,8F,13F,5F}); }
            case 10 -> { b(-4F,1F,2F,4F,9F,3F,t(R));b(-3F,9F,2F,3F,11F,3F,t(R));b(-0.8F,2F,3F,0.8F,9F,3.3F,W);b(-3F,4F,3F,3F,5.5F,3.3F,W); }
            case 11 -> { float f=MathHelper.sin(time*0.25F)*1.5F; for(int w=-1;w<=1;w+=2)wing(w,a*1.4F+f*0.1F,0xFFFF7A00,0xFFD3101C,new float[]{16F,13F,17F,11F,14F,8F}); }
            case 12 -> { for(int i=0;i<4;i++){float p=time*0.09F+i*1.5708F,x=MathHelper.cos(p)*11F,z=MathHelper.sin(p)*9F,y=4F+MathHelper.sin(p*2F)*2F;b(x-1F,y-1.5F,z-1F,x+1F,y+1.5F,z+1F,0xFFE0102A);b(x-0.5F,y-2.3F,z-0.5F,x+0.5F,y-1.5F,z+0.5F,0xFFFF6A70);} }
            case 13 -> { for(int w=-1;w<=1;w+=2){wing(w,a*1.2F,0xFFFFB6D5,0x00000000|0xFFD8F4FF,new float[]{8F,10F,9F,6F});} }
            case 14 -> { for(int w=-1;w<=1;w+=2)wing(w,a*1.6F,0xFFFF5FA8,0xFFC77DFF,new float[]{13F,9F,7F,11F,8F}); }
            case 15 -> { for(int w=-1;w<=1;w+=2){b(w*1F,2F,2.2F,w*6F,6F,3.6F,0xFFFF5FA8);b(w*0.5F,5F,2.4F,w*2.5F,12F,3.2F,0xFFFFB6D5);}b(-1.2F,3F,3F,1.2F,5.5F,4.2F,0xFFFF5FA8); }
            case 16 -> { for(int w=-1;w<=1;w+=2)wing(w,a*1.3F,0xFFFFFFFF,0xFFE4ECFF,new float[]{13F,12F,14F,10F,8F,5F}); }
            default -> {}
        }
    }
    static void extra(int id, MatrixStack matrices, OrderedRenderCommandQueue queue, int lightLevel, float a) {
        m = matrices; q = queue; light = lightLevel;
        switch (id) {
            case 1 -> { b(-4.6F,-0.5F,-2.8F,4.6F,1.8F,2.8F,t(R));b(1F,1.8F,-3F,3F,8F,-2.3F,t(R));b(1F,8F,-3F,3F,9F,-2.3F,W); }
            case 2 -> { b(0.5F,0.5F,-2.8F,3F,2.8F,-2F,t(PK));b(-3F,0.5F,-2.8F,-0.5F,2.8F,-2F,t(PK));b(-0.5F,1F,-3F,0.5F,2.3F,-2F,Y); }
            case 3 -> { for(int i=0;i<7;i++){float z=2F+i*1.4F,x=a*i*0.45F,y=10F-i*i*0.15F;b(x-1F,y-1F,z,x+1F,y+1F,z+1.6F,i>4?W:t(O));} }
            case 4 -> { for(int w=-1;w<=1;w+=2){b(w*4F,-1.5F,-2.8F,w*8.8F,1F,2.8F,t(R));b(w*5F,-3F,-1F,w*6.5F,-1.5F,1F,W);} }
            case 5 -> { b(-4.3F,9.5F,-2.4F,4.3F,11.5F,2.4F,t(0xFF18141A));b(-1.3F,9.2F,-2.7F,1.3F,11.8F,-2.4F,Y); }
            case 6 -> { for(int i=0;i<5;i++){b(-3F+i*0.6F,i*1.1F,-2.6F,-2.2F+i*0.6F,i*1.1F+0.8F,-2.1F,Y);b(2.2F-i*0.6F,i*1.1F,-2.6F,3F-i*0.6F,i*1.1F+0.8F,-2.1F,Y);}b(-1F,5.5F,-2.8F,1F,7.5F,-2.2F,R); }
            case 7 -> { float y=-5F+MathHelper.sin(time*0.2F)*1.2F; b(7F,y,-2F,11F,y+4F,2F,t(0xFFD3101C));b(7.8F,y+1F,-2.2F,8.6F,y+2F,-2F,W);b(9.4F,y+1F,-2.2F,10.2F,y+2F,-2F,W); }
            case 8 -> { for(int i=0;i<12;i++){float p=time*0.12F+i*0.5236F,x=MathHelper.cos(p)*9F,z=MathHelper.sin(p)*9F,y=20F-(time*0.35F+i*2F)%22F;b(x-0.5F,y,z-0.5F,x+0.5F,y+1.4F,z+0.5F,0xFFFF2A2A);} }
            case 9 -> { b(-4.6F,10F,-2.6F,4.6F,13F,2.6F,0xFFFF5FA8);b(-5.2F,13F,-3.2F,5.2F,15.5F,3.2F,0xFFFFB6D5); }
            case 10 -> { for(int i=0;i<4;i++){b(-3.2F+i*0.8F,i*0.9F,-2.5F,-2.5F+i*0.8F,i*0.9F+0.7F,-2.1F,W);b(2.5F-i*0.8F,i*0.9F,-2.5F,3.2F-i*0.8F,i*0.9F+0.7F,-2.1F,W);}b(-0.9F,3.6F,-2.7F,0.9F,5.2F,-2.2F,0xFFFF5FA8); }
            case 11 -> { b(5F,9F,-2.5F,8F,13F,2.5F,0xFFFF5FA8);b(6F,5F,-0.4F,6.6F,9F,0.4F,0xFFFFD24A);b(7.9F,10F,-0.8F,8.3F,11.5F,0.8F,0xFFFFD24A); }
            default -> {}
        }
    }
}
