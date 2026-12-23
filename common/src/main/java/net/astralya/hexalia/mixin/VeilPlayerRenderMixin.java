package net.astralya.hexalia.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.astralya.hexalia.effect.VeilAppearance;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LivingEntityRenderer.class)
abstract class VeilPlayerRenderMixin {
  @ModifyArgs(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V"))
  private void hexalia$fadeSkin(Args args, LivingEntity entity, float yaw, float partialTick,
      PoseStack pose, MultiBufferSource buffers, int light) {
    if (entity instanceof VeilAppearance veil && veil.hexalia$isVeiled() && !entity.isInvisible()) {
      float alpha = args.get(7);
      args.set(7, alpha * 0.65F);
    }
  }
}
