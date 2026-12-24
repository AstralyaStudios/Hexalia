package net.astralya.hexalia.entity.custom.projectile.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;

public final class GaleSacProjectileImpl {
  public static boolean canBreakWeb(ServerLevel level, BlockPos pos, ServerPlayer player) {
    return !MinecraftForge.EVENT_BUS.post(
        new BlockEvent.BreakEvent(level, pos, level.getBlockState(pos), player));
  }
}
