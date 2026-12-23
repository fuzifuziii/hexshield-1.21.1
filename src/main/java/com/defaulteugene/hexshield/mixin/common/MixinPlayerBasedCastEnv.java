package com.defaulteugene.hexshield.mixin.common;

import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv;
import com.defaulteugene.hexshield.registry.PotionEffects;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerBasedCastEnv.class)
public abstract class MixinPlayerBasedCastEnv {
    @ModifyExpressionValue(
            method = "isVecInRangeEnvironment",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D")
    )
    private double hexshield$extendRange(double distanceSquared) {
        LivingEntity caster = ((PlayerBasedCastEnv) (Object) this).getCastingEntity();
        MobEffect range = PotionEffects.INSTANCE.getEffectRangeContract();
        if (caster != null && caster.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(range)))
            return distanceSquared / 16.0;
        return distanceSquared;
    }
}
