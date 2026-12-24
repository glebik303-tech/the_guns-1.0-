package com.example.weapons;

import com.example.weapons.client.ItemRender;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

public class KnifeItem extends SwordItem implements Weapon {
    public KnifeItem() { super(Tiers.IRON, 4, -1.6f, new Properties()); }

    @Override public Kind kind() { return Kind.BUTTERFLY; }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return ItemRender.get(); }
        });
    }
}
