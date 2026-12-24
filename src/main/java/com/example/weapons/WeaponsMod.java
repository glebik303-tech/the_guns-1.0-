package com.example.weapons;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(WeaponsMod.ID)
public class WeaponsMod {
    public static final String ID = "weapons";
    public static final int FIRE = 0, RELOAD = 1;

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<Item> REVOLVER = ITEMS.register("revolver", () -> new GunItem(Kind.REVOLVER));
    public static final RegistryObject<Item> DEAGLE = ITEMS.register("deagle", () -> new GunItem(Kind.DEAGLE));
    public static final RegistryObject<Item> AK47 = ITEMS.register("ak47", () -> new GunItem(Kind.AK47));
    public static final RegistryObject<Item> BUTTERFLY = ITEMS.register("butterfly", KnifeItem::new);

    static {
        TABS.register("tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.weapons"))
                .icon(() -> new ItemStack(AK47.get()))
                .displayItems((params, out) -> {
                    out.accept(REVOLVER.get()); out.accept(DEAGLE.get());
                    out.accept(AK47.get()); out.accept(BUTTERFLY.get());
                }).build());
    }

    public static final SimpleChannel NET = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Action(int type) {}

    public WeaponsMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        TABS.register(bus);
        NET.registerMessage(0, Action.class,
                (m, buf) -> buf.writeByte(m.type()),
                buf -> new Action(buf.readByte()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> handle(ctx.get().getSender(), m.type()));
                    ctx.get().setPacketHandled(true);
                });
        MinecraftForge.EVENT_BUS.addListener(WeaponsMod::playerTick);
    }

    // Вся логика стрельбы проверяется на сервере
    private static void handle(ServerPlayer p, int type) {
        if (p == null || p.isSpectator()) return;
        ItemStack stack = p.getMainHandItem();
        Kind k = Weapon.of(stack);
        if (k == null || k == Kind.BUTTERFLY) return;
        var data = p.getPersistentData();
        long now = p.level().getGameTime();
        boolean reloading = data.getLong("wReloadEnd") > now && data.getInt("wReloadSlot") == p.getInventory().selected;

        if (type == RELOAD) {
            if (!reloading && Weapon.ammo(stack) < k.ammo) {
                data.putLong("wReloadEnd", now + k.reload);
                data.putInt("wReloadSlot", p.getInventory().selected);
                data.putString("wReloadKind", k.name());
            }
            return;
        }
        int ammo = Weapon.ammo(stack);
        // допуск в 1 тик на неравномерность сети
        if (reloading || ammo <= 0 || now - data.getLong("wLastShot") < k.delay - 1) return;
        data.putLong("wLastShot", now);
        stack.getOrCreateTag().putInt("Ammo", ammo - 1);

        float pitch = k == Kind.AK47 ? 1.5f : k == Kind.DEAGLE ? 1.1f : 0.8f;
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 2f, pitch);

        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getViewVector(1f).scale(80));
        end = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, end,
                new AABB(eye, end).inflate(1), e -> e != p && e instanceof LivingEntity && e.isAlive());
        if (hit != null) {
            hit.getEntity().invulnerableTime = 0;
            hit.getEntity().hurt(p.damageSources().playerAttack(p), k.damage);
            end = hit.getLocation();
        }
        p.serverLevel().sendParticles(ParticleTypes.CRIT, end.x, end.y, end.z, 6, 0.05, 0.05, 0.05, 0.1);
    }

    private static void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        var data = p.getPersistentData();
        long end = data.getLong("wReloadEnd");
        if (end == 0) return;
        ItemStack stack = p.getMainHandItem();
        Kind k = Weapon.of(stack);
        boolean same = k != null && k.name().equals(data.getString("wReloadKind"))
                && p.getInventory().selected == data.getInt("wReloadSlot");
        if (!same) data.putLong("wReloadEnd", 0);
        else if (p.level().getGameTime() >= end) {
            stack.getOrCreateTag().putInt("Ammo", k.ammo);
            data.putLong("wReloadEnd", 0);
        }
    }
}
