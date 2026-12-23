package com.defaulteugene.hexshield.mixin.common;

import com.defaulteugene.hexshield.mixin.api.IPersistentProjectile;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractArrow.class)
public abstract class AccessorPersistentProjectileEntity implements IPersistentProjectile {

    @Override
    @Accessor(value = "life")
    public abstract int getLife();

    @Override
    @Accessor(value = "life")
    public abstract void setLife(int life);

}
