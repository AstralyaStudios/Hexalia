package net.astralya.hexalia.entity.custom.projectile.fabric;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class GaleSacProjectileImpl {
  public static boolean canBreakWeb(ServerLevel level, BlockPos pos, ServerPlayer player) {
    return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, level.getBlockState(pos), level.getBlockEntity(pos));
  }
}
