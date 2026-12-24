package com.example.weapons.client;

import com.example.weapons.Kind;
import com.example.weapons.Weapon;
import com.example.weapons.WeaponsMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Ввод, выбор текущей анимации, покачивание камеры, счётчик патронов. */
@Mod.EventBusSubscriber(modid = WeaponsMod.ID, value = Dist.CLIENT)
public class ClientState {
    public static final KeyMapping INSPECT = key("key.weapons.inspect", GLFW.GLFW_KEY_H);
    public static final KeyMapping RELOAD = key("key.weapons.reload", GLFW.GLFW_KEY_R);

    private static KeyMapping key(String name, int code) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, "key.categories.weapons");
    }

    enum Act { NONE, DRAW, FIRE, RELOAD, INSPECT }

    static Act act = Act.NONE;
    static Anim anim;
    private static long ticks, start;
    private static int slot = -1, cooldown, swing, inspectCount;
    private static Kind held;
    private static boolean clicked, wasDown;

    private static void play(Act a, Anim n) { act = a; anim = n; start = ticks; }

    static float time(float partial) { return (ticks - start + partial) / 20f; }

    static float value(Anim.Ch c, float partial) { return anim == null ? 0 : anim.get(c, time(partial)); }

    static float idle(float partial) { return (ticks + partial) / 20f; }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { held = null; anim = null; slot = -1; return; }
        if (mc.isPaused()) return;
        ticks++;
        if (cooldown > 0) cooldown--;

        ItemStack stack = mc.player.getMainHandItem();
        Kind k = Weapon.of(stack);
        if (k != held || slot != mc.player.getInventory().selected) {
            held = k;
            slot = mc.player.getInventory().selected;
            cooldown = 0;
            anim = null;
            act = Act.NONE;
            if (k != null) { play(Act.DRAW, Anim.draw(k)); cooldown = 8; }
        }
        boolean down = mc.screen == null && mc.options.keyAttack.isDown();

        if (anim != null && time(0) >= anim.length) { anim = null; act = Act.NONE; }

        while (INSPECT.consumeClick()) {
            if (k != null && (act == Act.NONE || act == Act.DRAW)) play(Act.INSPECT, Anim.inspect(k, inspectCount++ % 2));
        }
        while (RELOAD.consumeClick()) reload(mc, stack, k);

        if (k != null && k != Kind.BUTTERFLY && cooldown == 0 && act != Act.RELOAD && (k.auto ? down : clicked)) {
            if (Weapon.ammo(stack) > 0) {
                WeaponsMod.NET.sendToServer(new WeaponsMod.Action(WeaponsMod.FIRE));
                play(Act.FIRE, Anim.fire(k, swing++ % 2));
                cooldown = k.delay;
            } else reload(mc, stack, k);
        }
        clicked = false;
        wasDown = down;
        sounds(mc);
    }

    private static void reload(Minecraft mc, ItemStack stack, Kind k) {
        if (k == null || k == Kind.BUTTERFLY || act == Act.RELOAD || Weapon.ammo(stack) >= k.ammo) return;
        WeaponsMod.NET.sendToServer(new WeaponsMod.Action(WeaponsMod.RELOAD));
        play(Act.RELOAD, Anim.reload(k));
    }

    // Щелчки по движению деталей: механизм, магазин, барабан, лезвие
    private static float lastSlide, lastBolt, lastMag, lastCyl, lastBlade;

    private static void sounds(Minecraft mc) {
        float slide = value(Anim.Ch.SLIDE, 0), bolt = value(Anim.Ch.BOLT, 0), mag = value(Anim.Ch.MAG, 0),
                cyl = value(Anim.Ch.CYL, 0), blade = value(Anim.Ch.BLADE, 0);
        if (act != Act.FIRE && (lastSlide < 2 && slide >= 2 || lastBolt < 2 && bolt >= 2))
            mc.player.playSound(SoundEvents.PISTON_EXTEND, .35f, 2f);
        if (lastMag > 1 && mag <= 1 || lastMag < 1 && mag >= 1) mc.player.playSound(SoundEvents.LEVER_CLICK, .7f, 1.3f);
        if ((lastCyl < .5f) != (cyl < .5f)) mc.player.playSound(SoundEvents.LEVER_CLICK, .7f, 1.8f);
        if (act != Act.NONE && Math.floor(lastBlade / 180) != Math.floor(blade / 180))
            mc.player.playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, .25f, 2f);
        lastSlide = slide; lastBolt = bolt; lastMag = mag; lastCyl = cyl; lastBlade = blade;
    }

    @SubscribeEvent
    public static void attack(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        if (!e.isAttack() || mc.player == null) return;
        Kind k = Weapon.of(mc.player.getMainHandItem());
        if (k == null) return;
        if (k == Kind.BUTTERFLY) {
            if (!wasDown) play(Act.FIRE, Anim.fire(k, swing++ % 2));
        } else {
            // стволы не бьют как предмет и не ломают блоки
            e.setSwingHand(false);
            e.setCanceled(true);
            if (!wasDown) clicked = true;
        }
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        if (anim == null || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        float pt = (float) e.getPartialTick();
        e.setPitch(e.getPitch() + value(Anim.Ch.CP, pt));
        e.setRoll(e.getRoll() + value(Anim.Ch.CR, pt));
        e.setYaw(e.getYaw() + value(Anim.Ch.CYAW, pt));
        if (act == Act.INSPECT) {
            // лёгкое "дыхание" камеры, плавно включается и выключается
            float t = time(pt), fade = Math.max(0, Math.min(1, Math.min(t, anim.length - t) * 2));
            e.setRoll(e.getRoll() + (float) Math.sin(t * 2.1) * .8f * fade);
            e.setYaw(e.getYaw() + (float) Math.sin(t * 1.3) * .6f * fade);
        }
    }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        ItemStack s = mc.player.getMainHandItem();
        Kind k = Weapon.of(s);
        if (k == null || k == Kind.BUTTERFLY) return;
        String text = act == Act.RELOAD ? "..." : Weapon.ammo(s) + " / " + k.ammo;
        e.getGuiGraphics().drawString(mc.font, text, mc.getWindow().getGuiScaledWidth() - mc.font.width(text) - 12,
                mc.getWindow().getGuiScaledHeight() - 20, 0xFFFFFF);
    }
}
