package net.astralya.hexalia.mixin;

import net.astralya.hexalia.effect.FadingVeil;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class VeilLocalPlayerMixin {
  @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
  private void hexalia$preventPushback(double x, double z, CallbackInfo ci) {
    if (FadingVeil.active((LocalPlayer) (Object) this)) ci.cancel();
  }
}
