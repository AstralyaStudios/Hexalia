package net.astralya.hexalia.mixin;

import net.astralya.hexalia.effect.custom.BrineglowEffect;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
abstract class BrineglowVisibilityMixin {
  @Inject(method = "getWaterVision", at = @At("HEAD"), cancellable = true)
  private void hexalia$improveWaterVision(CallbackInfoReturnable<Float> cir) {
    if (BrineglowEffect.activeUnderwater((LocalPlayer) (Object) this)) {
      cir.setReturnValue(1.0F);
    }
  }
}
