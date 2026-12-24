package com.example.weapons;

/** Характеристики оружия: патроны, урон, задержка выстрела (тики), авто, перезарядка (тики). */
public enum Kind {
    REVOLVER(6, 11f, 12, false, 56),
    DEAGLE(7, 9f, 7, false, 44),
    AK47(30, 5f, 2, true, 60),
    BUTTERFLY(0, 0f, 6, false, 0);

    public final int ammo, delay, reload;
    public final float damage;
    public final boolean auto;

    Kind(int ammo, float damage, int delay, boolean auto, int reload) {
        this.ammo = ammo; this.damage = damage; this.delay = delay; this.auto = auto; this.reload = reload;
    }
}
