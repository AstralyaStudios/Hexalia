package net.astralya.hexalia.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.astralya.hexalia.effect.FadingVeil;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RenderShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
abstract class VeilMistMixin {
  @Unique private static boolean hexalia$inside;
  @Unique private static float hexalia$density;
  @Unique private static long hexalia$lastFrame;

  @Inject(method = "renderScreenEffect", at = @At("HEAD"))
  private static void hexalia$drawMist(Minecraft client, PoseStack poses, CallbackInfo ci) {
    long now = Util.getMillis();
    long elapsed = now - hexalia$lastFrame;
    hexalia$lastFrame = now;
    hexalia$inside = false;
    if (elapsed > 500) hexalia$density = 0;
    var camera = client.gameRenderer.getMainCamera();
    if (client.player == null || camera.getEntity() != client.player
        || camera.isDetached()) {
      hexalia$density = 0;
      return;
    }
    var pos = camera.getBlockPosition();
    var level = client.player.level();
    var state = level.getBlockState(pos);
    if (FadingVeil.active(client.player) && state.getRenderShape() != RenderShape.INVISIBLE && state.isViewBlocking(level, pos)) {
      var eye = camera.getPosition().subtract(pos.getX(), pos.getY(), pos.getZ());
      for (var part : state.getCollisionShape(level, pos).toAabbs()) {
        if (part.contains(eye)) {
          hexalia$inside = true;
          break;
        }
      }
    }
    float step = Math.min(elapsed, 50) / 220F;
    hexalia$density = Mth.clamp(hexalia$density + (hexalia$inside ? step : -step), 0F, 1F);
    if (!hexalia$inside && hexalia$density == 0) return;

    // An opaque backing inside the wall prevents a view through culled interior faces.
    int alpha = hexalia$inside ? 255 : Math.round(255 * hexalia$density);
    var matrix = poses.last().pose();
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.depthMask(false);
    RenderSystem.setShader(GameRenderer::getPositionColorShader);
    var mesh = Tesselator.getInstance().getBuilder();
    mesh.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    double t = (now % 60000) * Math.PI / 30000;
    for (int row = 0; row < 12; row++) {
      for (int col = 0; col < 16; col++) {
        for (int corner = 0; corner < 4; corner++) {
          float x = (col + (corner == 1 || corner == 2 ? 1 : 0)) / 8F - 1;
          float y = (row + (corner >= 2 ? 1 : 0)) / 6F - 1;
          float fog = (float)(0.35 + 0.09 * Math.sin(x * 4 + y * 3 + t)
              + 0.07 * Math.cos(y * 5 - x * 2 - t * 2)) * hexalia$density;
          mesh.vertex(matrix, x * 3, y * 3, -0.5F)
              .color((int)(23 + 131 * fog), (int)(28 + 149 * fog), (int)(33 + 154 * fog), alpha).endVertex();
        }
      }
    }
    BufferUploader.drawWithShader(mesh.end());
    RenderSystem.depthMask(true);
    RenderSystem.disableBlend();
  }

  @Inject(method = "renderTex", at = @At("HEAD"), cancellable = true)
  private static void hexalia$replaceBlockOverlay(TextureAtlasSprite sprite, PoseStack pose,
      CallbackInfo ci) {
    if (hexalia$inside) ci.cancel();
  }
}
