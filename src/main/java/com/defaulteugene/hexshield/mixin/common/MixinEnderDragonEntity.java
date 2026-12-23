package com.defaulteugene.hexshield.mixin.common;

import com.defaulteugene.hexshield.mixin.api.ISoulDropEntity;
import com.defaulteugene.hexshield.registry.Items;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EnderDragon.class)
public class MixinEnderDragonEntity implements ISoulDropEntity {

    @Unique private boolean soulDropped = false;

    @Override
    @Unique
    public void setSoulDropped(boolean dropped) {
        soulDropped = dropped;
    }

    @Override
    @Unique
    public boolean getSoulDropped() {
        return soulDropped;
    }

    @Override
    public void dropSoul() {
        Entity entity = asEntity();
        if (entity.isAlive())
            return;

        if (getSoulDropped())
            return;

        setSoulDropped(true);

        entity.level().addFreshEntity(
                new ItemEntity(
                        entity.level(),
                        entity.getX(), entity.getY(), entity.getZ(),
                        new ItemStack(Items.INSTANCE.getDragonSoul())
                )
        );
    }


}
