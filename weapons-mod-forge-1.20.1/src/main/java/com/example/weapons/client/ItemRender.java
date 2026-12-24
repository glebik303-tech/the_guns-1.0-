package com.example.weapons.client;

import com.example.weapons.Kind;
import com.example.weapons.Weapon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Вид оружия в инвентаре, на земле и в руках у других игроков. */
public class ItemRender extends BlockEntityWithoutLevelRenderer {
    private static ItemRender instance;

    private ItemRender() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static ItemRender get() {
        if (instance == null) instance = new ItemRender();
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Kind k = Weapon.of(stack);
        if (k == null) return;
        ps.pushPose();
        ps.translate(.5, .5, .5);
        if (ctx == ItemDisplayContext.GUI) {
            float s = k == Kind.AK47 ? .72f : k == Kind.BUTTERFLY ? 1.4f : 1.5f;
            ps.scale(s, s, s);
            if (k == Kind.BUTTERFLY) {
                ps.mulPose(Axis.ZP.rotationDegrees(-45));
            } else {
                ps.mulPose(Axis.ZP.rotationDegrees(30));
                ps.mulPose(Axis.YP.rotationDegrees(-90));
                ps.translate(0, -1.5 / 32, (k == Kind.AK47 ? 6 : 4.5) / 32);
            }
        } else {
            if (k == Kind.BUTTERFLY) {
                ps.mulPose(Axis.YP.rotationDegrees(90));
                ps.translate(0, 5.0 / 32, 0);
            }
            ps.scale(.9f, .9f, .9f);
        }
        Draw.weapon(k, ps, buf, light, c -> 0f);
        ps.popPose();
    }
}
