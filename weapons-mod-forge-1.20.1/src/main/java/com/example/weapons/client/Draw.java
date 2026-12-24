package com.example.weapons.client;

import com.example.weapons.Kind;
import com.example.weapons.WeaponsMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import java.util.function.Function;

public class Draw {
    private static final ResourceLocation WHITE = new ResourceLocation(WeaponsMod.ID, "textures/white.png");
    private static final float U = 1f / 32f;

    /** v - значения каналов анимации */
    public static void weapon(Kind k, PoseStack ps, MultiBufferSource buf, int light, Function<Anim.Ch, Float> v) {
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for (Models.Box b : Models.get(k)) {
            ps.pushPose();
            switch (b.g()) {
                case SLIDE -> ps.translate(0, 0, v.apply(Anim.Ch.SLIDE) * U);
                case BOLT -> ps.translate(0, 0, v.apply(Anim.Ch.BOLT) * U);
                case MAG -> {
                    float d = v.apply(Anim.Ch.MAG);
                    ps.translate(0, -d * U, d * .2f * U);
                }
                case HAMMER -> around(ps, 0, 3.5f, 2f, Axis.XP, -v.apply(Anim.Ch.HAMMER));
                case CYL -> {
                    float open = v.apply(Anim.Ch.CYL);
                    ps.translate(-2.6f * open * U, -.8f * open * U, 0);
                    around(ps, 0, 3.5f, -2.8f, Axis.ZP, v.apply(Anim.Ch.CYLSPIN));
                }
                case BLADE -> around(ps, -1.15f, 0, 0, Axis.ZP, v.apply(Anim.Ch.BLADE));
                case BITE -> {
                    float blade = v.apply(Anim.Ch.BLADE);
                    around(ps, -1.15f, 0, 0, Axis.ZP, blade);
                    around(ps, 1.15f, 0, 0, Axis.ZP, v.apply(Anim.Ch.BITE) - blade);
                }
                default -> {}
            }
            box(ps, vc, b, light);
            ps.popPose();
        }
    }

    private static void around(PoseStack ps, float x, float y, float z, Axis axis, float deg) {
        ps.translate(x * U, y * U, z * U);
        ps.mulPose(axis.rotationDegrees(deg));
        ps.translate(-x * U, -y * U, -z * U);
    }

    public static void box(PoseStack ps, VertexConsumer vc, Models.Box b, int light) {
        ps.pushPose();
        ps.translate(b.x() * U, b.y() * U, b.z() * U);
        if (b.rx() != 0) ps.mulPose(Axis.XP.rotationDegrees(b.rx()));
        if (b.rz() != 0) ps.mulPose(Axis.ZP.rotationDegrees(b.rz()));
        float x = b.w() * U / 2, y = b.h() * U / 2, z = b.d() * U / 2;
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        int c = b.color();
        quad(vc, m, n, c, light, 0,0,1,  -x,-y,z,  x,-y,z,  x,y,z,  -x,y,z);
        quad(vc, m, n, c, light, 0,0,-1, x,-y,-z, -x,-y,-z, -x,y,-z, x,y,-z);
        quad(vc, m, n, c, light, 1,0,0,  x,-y,z,  x,-y,-z,  x,y,-z,  x,y,z);
        quad(vc, m, n, c, light, -1,0,0, -x,-y,-z, -x,-y,z, -x,y,z,  -x,y,-z);
        quad(vc, m, n, c, light, 0,1,0,  -x,y,z,   x,y,z,   x,y,-z,  -x,y,-z);
        quad(vc, m, n, c, light, 0,-1,0, -x,-y,-z, x,-y,-z, x,-y,z,  -x,-y,z);
        ps.popPose();
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n, int c, int light,
                             float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 12; i += 3) {
            vc.vertex(m, p[i], p[i + 1], p[i + 2]).color(c >> 16 & 255, c >> 8 & 255, c & 255, 255)
                    .uv(.5f, .5f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
        }
    }
}
