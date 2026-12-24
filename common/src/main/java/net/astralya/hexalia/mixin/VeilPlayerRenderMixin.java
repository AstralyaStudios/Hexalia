package net.astralya.hexalia.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.astralya.hexalia.effect.VeilAppearance;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntityRenderer.class)
abstract class VeilPlayerRenderMixin {
  @Redirect(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V"))
  private void hexalia$fadeSkin(EntityModel<?> model, PoseStack pose, VertexConsumer vertices,
      int light, int overlay, float red, float green, float blue, float alpha, LivingEntity entity) {
    if (entity instanceof VeilAppearance veil && veil.hexalia$isVeiled() && !entity.isInvisible()) {
      alpha *= 0.65F;
    }
    model.renderToBuffer(pose, vertices, light, overlay, red, green, blue, alpha);
  }
}
