package net.astralya.hexalia.mixin;

import net.astralya.hexalia.effect.FadingVeil;
import net.astralya.hexalia.effect.VeilAppearance;
import net.astralya.hexalia.particle.custom.ColoredSporeParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class VeilAppearanceMixin implements VeilAppearance {
  @Unique private static final EntityDataAccessor<Boolean> HEXALIA_VEILED =
      SynchedEntityData.defineId(Player.class, EntityDataSerializers.BOOLEAN);

  @Inject(method = "defineSynchedData", at = @At("TAIL"))
  private void hexalia$defineAppearance(SynchedEntityData.Builder builder, CallbackInfo ci) {
    builder.define(HEXALIA_VEILED, false);
  }

  @Override
  public boolean hexalia$isVeiled() {
    return ((Player) (Object) this).getEntityData().get(HEXALIA_VEILED);
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void hexalia$updateAppearance(CallbackInfo ci) {
    Player player = (Player) (Object) this;
    if (!(player.level() instanceof ServerLevel level)) return;
    boolean active = FadingVeil.active(player);
    player.getEntityData().set(HEXALIA_VEILED, active);
    if (active && !player.isInvisible() && player.getRandom().nextInt(35) == 0) {
      int color = player.getRandom().nextBoolean() ? 0x8395AA : 0xC4D5CE;
      var spore = new ColoredSporeParticleOptions(Vec3.fromRGB24(color).toVector3f());
      level.sendParticles(spore, player.getX(),
          player.getY(0.55), player.getZ(), 1, 0.24, 0.35, 0.24, 0.008);
    }
  }
}
