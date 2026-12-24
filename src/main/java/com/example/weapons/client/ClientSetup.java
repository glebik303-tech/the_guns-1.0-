package com.example.weapons.client;

import com.example.weapons.WeaponsMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WeaponsMod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {
    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(ClientState.INSPECT);
        e.register(ClientState.RELOAD);
    }
}
