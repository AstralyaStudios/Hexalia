package net.astralya.hexalia.mixin;

import net.astralya.hexalia.effect.FadingVeil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class VeilMovementValidationMixin {
  @Shadow public ServerPlayer player;

  @Inject(method = "isPlayerCollidingWithAnythingNew", at = @At("HEAD"), cancellable = true)
  private void hexalia$validateResolvedMove(LevelReader level, AABB previous, double x, double y,
      double z, CallbackInfoReturnable<Boolean> cir) {
    if (FadingVeil.active(player)) {
      // The server has already moved the player through the axis-specific collision solver.
      cir.setReturnValue(player.distanceToSqr(x, y, z) > 1.0E-10);
    }
  }
}
