package com.example.weapons;

import com.example.weapons.client.ItemRender;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

public class GunItem extends Item implements Weapon {
    private final Kind kind;

    public GunItem(Kind kind) { super(new Properties().stacksTo(1)); this.kind = kind; }

    @Override public Kind kind() { return kind; }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return ItemRender.get(); }
        });
    }
}
