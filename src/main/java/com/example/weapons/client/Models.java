package com.example.weapons.client;

import com.example.weapons.Kind;
import java.util.ArrayList;
import java.util.List;

/**
 * 3D-модели из кубиков. Единица = 1/32 блока.
 * Пистолеты и AK: ствол смотрит в -Z, рука в точке (0,0,0).
 * Нож: лежит в плоскости XY, лезвие вверх, ось рукоятей около (0,0,0).
 */
public class Models {
    public enum G { BODY, SLIDE, HAMMER, MAG, CYL, BOLT, BLADE, SAFE, BITE }

    /** центр, размер, наклон вокруг X и Z (градусы) */
    public record Box(G g, int color, float x, float y, float z, float w, float h, float d, float rx, float rz) {}

    private static final int BLACK = 0x1C1C1E, DARK = 0x33353A, STEEL = 0x8D939C, LIGHT = 0xC9CED6,
            WOOD = 0x8A4B22, WOOD2 = 0x6B3716, GOLD = 0xD4A83A, BLUE = 0x2456C9, PURPLE = 0x7A35B8;

    private final List<Box> list = new ArrayList<>();

    private void b(G g, int c, double x, double y, double z, double w, double h, double d) { t(g, c, x, y, z, w, h, d, 0, 0); }

    private void t(G g, int c, double x, double y, double z, double w, double h, double d, double rx, double rz) {
        list.add(new Box(g, c, (float) x, (float) y, (float) z, (float) w, (float) h, (float) d, (float) rx, (float) rz));
    }

    private static final List<Box> REVOLVER = revolver(), DEAGLE = deagle(), AK = ak(), KNIFE = knife();

    public static List<Box> get(Kind k) {
        return switch (k) { case REVOLVER -> REVOLVER; case DEAGLE -> DEAGLE; case AK47 -> AK; case BUTTERFLY -> KNIFE; };
    }

    private static List<Box> revolver() {
        Models m = new Models();
        // рукоять из дерева с медальоном
        m.t(G.BODY, WOOD, 0,-1.2,1, 2,6,3, -18,0);
        m.t(G.BODY, WOOD2, 0,-4.1,2.1, 2.3,2,3.6, -18,0);
        m.b(G.BODY, GOLD, 0,-.8,.9, 2.3,1,1);
        // рамка и спуск
        m.b(G.BODY, STEEL, 0,2,.2, 1.8,1.4,3); m.b(G.BODY, STEEL, 0,2,-2.8, 1.4,.8,4);
        m.b(G.BODY, STEEL, 0,5.3,-2.6, 1.4,.7,7);
        m.b(G.BODY, DARK, 0,.2,-2.4, .5,.5,3); m.b(G.BODY, DARK, 0,.8,-3.8, .5,1.6,.5); m.t(G.BODY, BLACK, 0,1,-2, .5,1.6,.5, 15,0);
        // длинный ствол, планка, мушка
        m.b(G.BODY, LIGHT, 0,4.3,-10, 1.6,1.6,9); m.b(G.BODY, STEEL, 0,5.35,-10, .9,.6,9);
        m.b(G.BODY, STEEL, 0,3,-8.6, 1,1,6); m.b(G.BODY, BLACK, 0,4.3,-14.6, .9,.9,.3);
        m.b(G.BODY, BLACK, 0,6.1,-13.8, .4,1,1);
        // барабан (восьмигранник)
        for (int a = 0; a < 180; a += 45) m.t(G.CYL, a % 90 == 0 ? LIGHT : STEEL, 0,3.5,-2.8, 3.2,1.35,3.8, 0,a);
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i;
            m.b(G.CYL, GOLD, Math.cos(a) * .95, 3.5 + Math.sin(a) * .95, -.85, .55,.55,.25);
        }
        m.t(G.HAMMER, DARK, 0,5.2,1.6, .8,2,1, 25,0);
        return m.list;
    }

    private static List<Box> deagle() {
        Models m = new Models();
        m.t(G.BODY, BLACK, 0,-1.4,1, 2.1,6.4,3.4, -12,0);
        for (int i = 0; i < 4; i++) m.t(G.BODY, DARK, 0,-3 + i * 1.1, 1.3 - i * .23, 2.3,.4,2.6, -12,0);
        m.b(G.BODY, DARK, 0,2.2,-3, 2,1.2,11);
        m.b(G.BODY, DARK, 0,-.3,-2.6, .5,.5,3.4); m.b(G.BODY, DARK, 0,.6,-4.3, .5,2,.5); m.t(G.BODY, BLACK, 0,.9,-1.8, .5,1.6,.5, 12,0);
        // массивный золотой затвор и ствол
        m.b(G.BODY, GOLD, 0,3.7,-8.6, 2.2,2,6.4); m.b(G.BODY, BLACK, 0,3.7,-11.9, 1,1,.3);
        m.b(G.BODY, GOLD, 0,4.9,-8.6, 1.2,.6,6.4); m.b(G.BODY, BLACK, 0,5.5,-11.2, .4,.7,.8);
        m.b(G.SLIDE, GOLD, 0,3.9,-1.6, 2.3,2.3,7.6); m.b(G.SLIDE, GOLD, 0,5.2,-2.2, 1.2,.4,6);
        for (int i = 0; i < 4; i++) m.b(G.SLIDE, BLACK, 0,3.9,.2 + i * .5, 2.4,1.7,.22);
        m.b(G.SLIDE, BLACK, .7,5.3,1.8, .5,.7,.6); m.b(G.SLIDE, BLACK, -.7,5.3,1.8, .5,.7,.6);
        m.t(G.HAMMER, DARK, 0,3.8,2.8, .7,1.6,.8, 20,0);
        m.t(G.MAG, STEEL, 0,-1.8,1.1, 1.4,6,2.4, -12,0);
        m.t(G.MAG, BLACK, 0,-4.9,1.75, 2.3,.8,3.6, -12,0);
        return m.list;
    }

    private static List<Box> ak() {
        Models m = new Models();
        // рукоять, ствольная коробка, крышка
        m.t(G.BODY, WOOD2, 0,-1.6,.8, 1.8,5.4,2.6, -20,0);
        m.b(G.BODY, DARK, 0,2.4,-3, 2.4,2.6,13); m.b(G.BODY, BLACK, 0,4.1,-2, 2,1,10.5); m.b(G.BODY, BLACK, 0,4.9,-6.8, 1,1,2);
        m.b(G.BODY, BLACK, 0,-.3,-2.5, .5,.5,3.6); m.t(G.BODY, BLACK, 0,.4,-1.8, .5,1.6,.5, 12,0);
        // приклад
        m.t(G.BODY, WOOD, 0,1.7,6.5, 2,2.6,6.5, -8,0); m.t(G.BODY, WOOD, 0,.8,11.5, 2.1,4,5.5, -8,0); m.t(G.BODY, BLACK, 0,.4,14.4, 2.3,4.6,.8, -8,0);
        // цевьё, газовая трубка, ствол, мушка, дульный тормоз
        m.b(G.BODY, WOOD, 0,2,-13, 2.6,2.2,7); m.b(G.BODY, WOOD2, 0,4,-13, 1.9,1.5,6.4);
        for (int i = 0; i < 3; i++) m.b(G.BODY, BLACK, 0,4,-11 - i * 1.6, 2,.5,.5);
        m.b(G.BODY, STEEL, 0,3.9,-18.5, 1,1,5); m.b(G.BODY, DARK, 0,2.4,-21, 1.1,1.1,10);
        m.b(G.BODY, BLACK, 0,4,-21.5, .8,2.6,1); m.b(G.BODY, BLACK, 0,5.8,-21.5, .3,1.2,.4);
        m.b(G.BODY, BLACK, 0,2.4,-26.8, 1.6,1.6,2.2);
        m.b(G.BOLT, LIGHT, 1.5,3.4,-3, .7,.7,.9); m.b(G.BOLT, STEEL, 1.25,3.4,-4.2, .3,.7,3);
        // изогнутый магазин
        m.t(G.MAG, BLACK, 0,-.3,-6.4, 1.7,3.4,3.6, 8,0); m.t(G.MAG, DARK, 0,-3.1,-7.1, 1.7,3.2,3.6, 20,0);
        m.t(G.MAG, BLACK, 0,-5.6,-8.4, 1.7,3,3.6, 33,0); m.t(G.MAG, DARK, 0,-7.6,-10.1, 1.9,1,3.8, 40,0);
        return m.list;
    }

    private static List<Box> knife() {
        Models m = new Models();
        // клинок: градиент синий-фиолетовый, скос острия
        m.b(G.BLADE, DARK, 0,.4,0, 2.6,1.6,.45);
        m.b(G.BLADE, BLUE, 0,2.8,0, 1.9,3.4,.32); m.b(G.BLADE, PURPLE, 0,6.2,0, 1.9,3.4,.32);
        m.b(G.BLADE, LIGHT, .85,4.5,0, .35,6.8,.36);
        m.b(G.BLADE, PURPLE, -.2,8.5,0, 1.5,1.3,.3); m.b(G.BLADE, PURPLE, -.45,9.6,0, 1,1,.28); m.b(G.BLADE, LIGHT, -.65,10.4,0, .5,.7,.26);
        // две рукояти со штифтами и прорезями
        for (G g : new G[]{G.SAFE, G.BITE}) {
            double x = g == G.SAFE ? -1.15 : 1.15;
            m.b(g, STEEL, x,-4.6,0, 1.7,10,.9);
            m.b(g, GOLD, x,0,0, .8,.8,1.2); m.b(g, GOLD, x,-9.2,0, .8,.8,1.2);
            for (int i = 0; i < 4; i++) m.b(g, BLACK, x,-1.9 - i * 1.9, 0, .7,1.2,1);
        }
        m.b(G.BITE, BLACK, 1.15,-10,0, .6,1,.5);
        return m.list;
    }
}
