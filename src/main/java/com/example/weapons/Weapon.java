package com.example.weapons;

import net.minecraft.world.item.ItemStack;

public interface Weapon {
    Kind kind();

    static Kind of(ItemStack s) { return s.getItem() instanceof Weapon w ? w.kind() : null; }

    static int ammo(ItemStack s) {
        return s.hasTag() && s.getTag().contains("Ammo") ? s.getTag().getInt("Ammo") : of(s).ammo;
    }
}
