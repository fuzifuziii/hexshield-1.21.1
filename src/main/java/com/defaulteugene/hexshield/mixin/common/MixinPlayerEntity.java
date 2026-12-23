package com.defaulteugene.hexshield.mixin.common;

import com.defaulteugene.hexshield.Reference;
import com.defaulteugene.hexshield.entity.data.PlayerDataSacrificialContract;
import com.defaulteugene.hexshield.mixin.api.IPlayerEntity;
import com.defaulteugene.hexshield.registry.PotionEffects;
import com.defaulteugene.hexshield.utils.MediaCastingUtil;
import com.defaulteugene.hexshield.utils.FlightMediaAccount;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;

@Mixin(Player.class)
public abstract class MixinPlayerEntity implements IPlayerEntity {
    @Unique private final Set<String> hexshield$activeContracts = new HashSet<>();
    @Unique private final FlightMediaAccount hexshield$flightAccount = new FlightMediaAccount();
    @Unique private boolean hexshield$grantedFlight;
    @Unique private final String hexshield$nbtTag = Reference.MOD_ID + ":contracts";

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void hexshield$readContracts(CompoundTag tag, CallbackInfo ci) {
        hexshield$flightAccount.restore(tag.getInt("hexshield:flight_media_debt"));
        if (!tag.contains(hexshield$nbtTag)) return;
        CompoundTag contracts = tag.getCompound(hexshield$nbtTag);
        PlayerDataSacrificialContract.INSTANCE.getMapContractToEffect().keySet().forEach(name -> {
            if (contracts.getBoolean(name)) hexshield$activeContracts.add(name);
            else hexshield$activeContracts.remove(name);
        });
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void hexshield$writeContracts(CompoundTag tag, CallbackInfo ci) {
        tag.putInt("hexshield:flight_media_debt", hexshield$flightAccount.pending());
        CompoundTag contracts = new CompoundTag();
        PlayerDataSacrificialContract.INSTANCE.getMapContractToEffect().keySet()
                .forEach(name -> contracts.putBoolean(name, hexshield$activeContracts.contains(name)));
        tag.put(hexshield$nbtTag, contracts);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void hexshield$tickContracts(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer) {
            PlayerDataSacrificialContract.INSTANCE.applyContracts((Player) (Object) this);
            Player player = (Player) (Object) this;
            boolean flightEffect = player.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(PotionEffects.INSTANCE.getEffectEverwingsContract()));
            if (hexshield$grantedFlight && !flightEffect && !player.isCreative() && !player.isSpectator()) {
                tickEverwingsContractCounter(false);
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
            }
            hexshield$grantedFlight = flightEffect;
        }
    }

    @Override public Set<String> getActiveContracts() { return hexshield$activeContracts; }
    @Override public boolean isContractActive(String name) { return hexshield$activeContracts.contains(name); }

    @Override
    public void setContractActive(String name, boolean active) {
        Holder<MobEffect> effect = PlayerDataSacrificialContract.INSTANCE.getMapContractToEffect().get(name);
        if (effect == null) return;
        Player player = (Player) (Object) this;
        if (active) {
            hexshield$activeContracts.add(name);
            player.addEffect(new MobEffectInstance(effect, -1, 0, true, false, true));
        } else {
            hexshield$activeContracts.remove(name);
            player.removeEffect(effect);
        }
    }

    @Override
    public boolean tickEverwingsContractCounter(boolean flying) {
        if (!((Object) this instanceof ServerPlayer player)) return true;
        return hexshield$flightAccount.tick(flying,
                due -> MediaCastingUtil.INSTANCE.withdrawMediaDirect(player, due, false, true) <= 0,
                due -> MediaCastingUtil.INSTANCE.withdrawMediaDirect(player, due, false, false) <= 0);
    }
}
