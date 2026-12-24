package net.astralya.hexalia.entity.custom.projectile.neoforge;

import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class GaleSacProjectileImpl {
  public static boolean canBreakWeb(ServerLevel level, BlockPos pos, ServerPlayer player) {
    return !NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, level.getBlockState(pos), player)).isCanceled();
  }
}
