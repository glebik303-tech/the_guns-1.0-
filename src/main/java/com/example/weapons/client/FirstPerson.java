package com.example.weapons.client;

import com.example.weapons.Kind;
import com.example.weapons.Weapon;
import com.example.weapons.WeaponsMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Полностью своя отрисовка рук и оружия от первого лица. */
@Mod.EventBusSubscriber(modid = WeaponsMod.ID, value = Dist.CLIENT)
public class FirstPerson {
    private static final float U = 1f / 32f;

    @SubscribeEvent
    public static void render(RenderHandEvent e) {
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer p = mc.player;
        if (p == null) return;
        Kind k = Weapon.of(p.getMainHandItem());
        if (k == null) return;
        e.setCanceled(true);
        if (e.getHand() != InteractionHand.MAIN_HAND || p.isInvisible()) return;

        float pt = e.getPartialTick();
        PoseStack ps = e.getPoseStack();
        MultiBufferSource buf = e.getMultiBufferSource();
        int light = e.getPackedLight();

        ps.pushPose();
        // инерция при повороте головы и дыхание
        ps.mulPose(Axis.XP.rotationDegrees((p.getViewXRot(pt) - Mth.lerp(pt, mc.player.xBobO, mc.player.xBob)) * .08f));
        ps.mulPose(Axis.YP.rotationDegrees((p.getViewYRot(pt) - Mth.lerp(pt, mc.player.yBobO, mc.player.yBob)) * .08f));
        float breathe = Mth.sin(ClientState.idle(pt) * 1.8f) * .006f;
        boolean sprint = p.isSprinting() && ClientState.act == ClientState.Act.NONE;

        float bx = k == Kind.AK47 ? .24f : .30f, by = k == Kind.BUTTERFLY ? -.27f : -.30f, bz = k == Kind.AK47 ? -.58f : -.66f;

        ps.pushPose();
        ps.translate(bx + v(Anim.Ch.PX, pt), by + breathe + v(Anim.Ch.PY, pt), bz + v(Anim.Ch.PZ, pt));
        if (sprint) {
            ps.translate(0, -.08, .05);
            ps.mulPose(Axis.YP.rotationDegrees(25));
            ps.mulPose(Axis.XP.rotationDegrees(-15));
        }
        ps.mulPose(Axis.YP.rotationDegrees((k == Kind.BUTTERFLY ? -15 : 4) + v(Anim.Ch.RY, pt)));
        ps.mulPose(Axis.XP.rotationDegrees(v(Anim.Ch.RX, pt)));
        ps.mulPose(Axis.ZP.rotationDegrees(v(Anim.Ch.RZ, pt)));

        // положение кистей (до вращения трюков: ладонь на месте, оружие крутится)
        Vector3f right = ps.last().pose().transformPosition(new Vector3f(0, (k == Kind.BUTTERFLY ? -5 : -1.5f) * U, U));
        Vector3f def = k == Kind.AK47 ? new Vector3f(0, 0, -13) : new Vector3f(-6, -15, 3);
        def.add(v(Anim.Ch.LX, pt), v(Anim.Ch.LY, pt), v(Anim.Ch.LZ, pt)).mul(U);
        Vector3f left = ps.last().pose().transformPosition(def);
        boolean showLeft = k == Kind.AK47 || k != Kind.BUTTERFLY && ClientState.act != ClientState.Act.NONE;

        ps.pushPose();
        ps.translate(0, v(Anim.Ch.TOSS, pt), 0);
        float py = k == Kind.BUTTERFLY ? -3 : .8f, pz = k == Kind.BUTTERFLY ? 0 : -2.5f;
        ps.translate(0, py * U, pz * U);
        // нож крутится в плоскости клинка, стволы - через спусковую скобу
        ps.mulPose((k == Kind.BUTTERFLY ? Axis.ZP : Axis.XP).rotationDegrees(v(Anim.Ch.SPIN, pt)));
        ps.translate(0, -py * U, -pz * U);
        Draw.weapon(k, ps, buf, light, c -> ClientState.value(c, pt));

        if (ClientState.act == ClientState.Act.FIRE && k != Kind.BUTTERFLY && ClientState.time(pt) < .06f) {
            float z = k == Kind.AK47 ? -30 : k == Kind.DEAGLE ? -14 : -17, y = k == Kind.AK47 ? 2.4f : 4;
            var vc = buf.getBuffer(RenderType.entityCutoutNoCull(new net.minecraft.resources.ResourceLocation(WeaponsMod.ID, "textures/white.png")));
            for (int a = 0; a < 180; a += 45)
                Draw.box(ps, vc, new Models.Box(Models.G.BODY, a % 90 == 0 ? 0xFFE066 : 0xFF8A1F, 0, y, z, 5, .7f, 1, 0, a), 0xF000F0);
        }
        ps.popPose();
        ps.popPose();

        arm(ps, buf, light, p, true, right, new Vector3f(.75f, -1.05f, -.05f));
        if (showLeft) arm(ps, buf, light, p, false, left, new Vector3f(-.55f, -1.1f, -.1f));
        ps.popPose();
    }

    private static float v(Anim.Ch c, float pt) { return ClientState.value(c, pt); }

    /** Рука из скина игрока: тянется от "локтя" к точке кисти. */
    private static void arm(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p,
                            boolean right, Vector3f hand, Vector3f elbow) {
        PlayerRenderer r = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().<AbstractClientPlayer>getRenderer(p);
        PlayerModel<AbstractClientPlayer> model = r.getModel();
        boolean slim = "slim".equals(p.getModelName());
        float cx = (slim ? .5f : 1f) * (right ? -1 : 1);
        Vector3f dir = new Vector3f(hand).sub(elbow).normalize();

        ps.pushPose();
        ps.translate(hand.x, hand.y, hand.z);
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), dir));
        ps.scale(.7f, 1f, .7f);
        ps.translate(-cx / 16f, -10f / 16f, 0);
        var vc = buf.getBuffer(RenderType.entityTranslucent(p.getSkinTextureLocation()));
        for (ModelPart part : right ? new ModelPart[]{model.rightArm, model.rightSleeve} : new ModelPart[]{model.leftArm, model.leftSleeve}) {
            PartPose old = part.storePose();
            boolean visible = part.visible;
            part.loadPose(PartPose.ZERO);
            part.visible = true;
            part.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
            part.loadPose(old);
            part.visible = visible;
        }
        ps.popPose();
    }
}
