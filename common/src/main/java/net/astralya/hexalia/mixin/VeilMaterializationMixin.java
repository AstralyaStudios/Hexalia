package net.astralya.hexalia.mixin;

import net.astralya.hexalia.effect.FadingVeil;
import net.astralya.hexalia.effect.ModMobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class VeilMaterializationMixin {
  @Unique private ServerLevel hexalia$veilLevel;
  @Unique private Vec3 hexalia$clearPosition;

  @Inject(method = "onEffectAdded", at = @At("TAIL"))
  private void hexalia$veilAdded(MobEffectInstance effect, Entity source, CallbackInfo ci) {
    if (effect.getEffect().equals(ModMobEffects.holder(ModMobEffects.FADING_VEIL))) {
      hexalia$observeVeil();
    }
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void hexalia$tickVeil(CallbackInfo ci) {
    hexalia$observeVeil();
  }

  @Unique
  private void hexalia$observeVeil() {
    ServerPlayer player = (ServerPlayer) (Object) this;
    ServerLevel level = player.serverLevel();
    if (hexalia$veilLevel != level || !player.isAlive() || player.isRemoved()) {
      hexalia$veilLevel = null;
      hexalia$clearPosition = null;
    }
    if (!player.isAlive() || player.isRemoved()) return;
    if (FadingVeil.active(player)) {
      hexalia$veilLevel = level;
      if (FadingVeil.clear(player, player.position())) hexalia$clearPosition = player.position();
    } else if (hexalia$veilLevel != null) {
      Vec3 previous = hexalia$clearPosition;
      hexalia$veilLevel = null;
      hexalia$clearPosition = null;
      FadingVeil.materialize(player, previous);
    }
  }
}
