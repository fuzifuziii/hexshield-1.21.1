package com.defaulteugene.hexshield.mixin.common;

import com.defaulteugene.hexshield.registry.PotionEffects;
import at.petrak.hexcasting.common.lib.HexDamageTypes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
    @Shadow public abstract boolean hasEffect(Holder<MobEffect> effect);

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void hexshield$resistDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.INSTANCE.getEffectResistanceContract()))) return;
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.LAVA) || source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.FREEZE) || source.is(DamageTypes.LIGHTNING_BOLT) || source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FLY_INTO_WALL) || source.is(DamageTypes.STARVE)
                || source.is(DamageTypes.FALL) || source.is(DamageTypes.WITHER)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float hexshield$doubleUnprotectedDamage(float amount, DamageSource source, float originalAmount) {
        return hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.INSTANCE.getEffectResistanceContract()))
                && !source.is(HexDamageTypes.OVERCAST) ? amount * 2 : amount;
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void hexshield$successfulHit(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity victim = (LivingEntity) (Object) this;
        if (!cir.getReturnValueZ() || amount <= 0 || victim.level().isClientSide()
                || !(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) return;
        if (attacker instanceof Player && source.getDirectEntity() == attacker) {
            if (attacker.isAlive() && attacker.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.INSTANCE.getEffectVampireContract())))
                attacker.setHealth(Math.min(attacker.getMaxHealth(), attacker.getHealth() + 2));
            if (attacker.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.INSTANCE.getEffectCursedContract()))) {
                var effects = java.util.List.of(net.minecraft.world.effect.MobEffects.POISON,
                        net.minecraft.world.effect.MobEffects.BLINDNESS, net.minecraft.world.effect.MobEffects.WITHER,
                        net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN, net.minecraft.world.effect.MobEffects.CONFUSION,
                        net.minecraft.world.effect.MobEffects.DARKNESS);
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(effects.get(attacker.getRandom().nextInt(effects.size())), 200, 3), attacker);
            }
        }
        if (victim instanceof Player && victim.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.INSTANCE.getEffectCursedContract()))) {
            for (var effect : java.util.List.copyOf(attacker.getActiveEffects()))
                if (effect.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL)
                    victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect.getEffect(), 100, 0));
        }
    }

    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void hexshield$preventVampireHealing(float amount, CallbackInfo ci) {
        if ((Object) this instanceof Player player && player.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.INSTANCE.getEffectVampireContract())))
            ci.cancel();
    }
}
