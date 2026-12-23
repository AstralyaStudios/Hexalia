package net.astralya.hexalia.effect;

import net.astralya.hexalia.gameplay.enchantedplant.WaylockField;
import net.astralya.hexalia.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class FadingVeil {
  private FadingVeil() {}

  public static boolean active(Entity entity) {
    return entity instanceof Player player
        && player.hasEffect(ModMobEffects.holder(ModMobEffects.FADING_VEIL));
  }

  private static AABB standing(ServerPlayer player, Vec3 feet) {
    return player.getDimensions(Pose.STANDING).makeBoundingBox(feet);
  }

  public static boolean clear(ServerPlayer player, Vec3 feet) {
    var level = player.serverLevel();
    var box = standing(player, feet);
    return WaylockField.collisionChunksLoaded(level, box) && level.noCollision(player, box);
  }

  public static void materialize(ServerPlayer player, Vec3 previous) {
    Vec3 origin = player.position();
    if (clear(player, origin)) return;
    Vec3 best = null;
    double bestDistance = Double.POSITIVE_INFINITY;
    boolean sameElevation = false;
    var level = player.serverLevel();
    for (BlockPos floor : BlockPos.betweenClosed(BlockPos.containing(origin.add(-3, -5, -3)),
        BlockPos.containing(origin.add(3, 3, 3)))) {
      if (!WaylockField.collisionChunksLoaded(level, new AABB(floor))) continue;
      var support = level.getBlockState(floor).getCollisionShape(level, floor, CollisionContext.of(player));
      for (AABB part : support.toAabbs()) {
        Vec3 candidate = new Vec3(floor.getX() + (part.minX + part.maxX) / 2,
            floor.getY() + part.maxY, floor.getZ() + (part.minZ + part.maxZ) / 2);
        double distance = origin.distanceToSqr(candidate);
        boolean same = Math.abs(candidate.y - origin.y) < 1.0E-6;
        if (distance > 9 || (sameElevation && !same)
            || (same == sameElevation && distance >= bestDistance)) continue;
        if (safe(player, candidate) && reachable(player, candidate)) {
          best = candidate;
          bestDistance = distance;
          sameElevation = same;
        }
      }
    }
    if (best == null && previous != null && reachable(player, previous) && safe(player, previous)) {
      best = previous;
    }
    if (best != null) {
      player.stopRiding();
      // Direct same-level travel uses the same Waylock exemption as a Warping Idol.
      player.teleportTo(best.x, best.y, best.z);
      level.playSound(null, best.x, best.y, best.z, SoundEvents.CHORUS_FRUIT_TELEPORT,
          player.getSoundSource(), 0.3F, 0.85F);
    }
  }

  private static boolean safe(ServerPlayer player, Vec3 feet) {
    ServerLevel level = player.serverLevel();
    AABB box = standing(player, feet);
    if (box.minY <= level.getMinBuildHeight() || box.maxY > level.getMaxBuildHeight()
        || !level.getWorldBorder().isWithinBounds(box.minX, box.minZ)
        || !level.getWorldBorder().isWithinBounds(box.maxX, box.maxZ)
        || !clear(player, feet)) return false;
    AABB foot = new AABB(feet.x - 0.01, feet.y - 1.0E-5, feet.z - 0.01,
        feet.x + 0.01, feet.y, feet.z + 0.01);
    if (!level.getBlockCollisions(player, foot).iterator().hasNext()) return false;
    BlockPos lower = BlockPos.containing(box.minX, box.minY - 1.0E-5, box.minZ);
    BlockPos upper = BlockPos.containing(box.maxX - 1.0E-7, box.maxY - 1.0E-7, box.maxZ - 1.0E-7);
    for (BlockPos pos : BlockPos.betweenClosed(lower, upper)) {
      var state = level.getBlockState(pos);
      if (!state.getFluidState().isEmpty() || player.getType().isBlockDangerous(state)
          || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.WITHER_ROSE)
          || state.is(BlockTags.CAMPFIRES) || state.is(Blocks.MAGMA_BLOCK)
          || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.CACTUS)) return false;
    }
    return true;
  }

  private static boolean reachable(ServerPlayer player, Vec3 destination) {
    Vec3 delta = destination.subtract(player.position());
    if (delta.lengthSqr() > 64 * 64) return false;
    int steps = Math.max(1, (int) Math.ceil(delta.length() * 2));
    Vec3 step = delta.scale(1.0 / steps);
    AABB start = standing(player, player.position());
    var level = player.serverLevel();
    for (int i = 0; i < steps; i++) {
      AABB sweep = start.move(step.scale(i)).expandTowards(step).deflate(1.0E-7);
      if (!WaylockField.collisionChunksLoaded(level, sweep)) return false;
      for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(sweep.minX - 1, sweep.minY - 1, sweep.minZ - 1),
          BlockPos.containing(sweep.maxX + 1, sweep.maxY + 1, sweep.maxZ + 1))) {
        var state = level.getBlockState(pos);
        if (!state.is(ModTags.Blocks.PHASE_IMMUNE)) continue;
        if (sweep.intersects(new AABB(pos))) return false;
        for (AABB part : state.getCollisionShape(level, pos, CollisionContext.of(player)).toAabbs()) {
          if (sweep.intersects(part.move(pos))) return false;
        }
      }
    }
    return true;
  }
}
