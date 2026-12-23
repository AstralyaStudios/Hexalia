package net.astralya.hexalia.gameplay.enchantedplant;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.astralya.hexalia.HexaliaConfig;
import net.astralya.hexalia.block.entity.custom.WaylockBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Owned by one ServerLevel. Only loaded Waylocks are indexed, including during chunk reloads. */
public final class WaylockField {
  public interface Holder {
    WaylockField hexalia$waylocks();
  }

  private final Long2ObjectOpenHashMap<Set<WaylockBlockEntity>> byChunk =
      new Long2ObjectOpenHashMap<>();
  private final Set<Entity> redirecting = new HashSet<>();

  public static WaylockField of(ServerLevel level) {
    return ((Holder) level).hexalia$waylocks();
  }

  public void add(WaylockBlockEntity plant) {
    byChunk
        .computeIfAbsent(ChunkPos.asLong(plant.getBlockPos()), key -> new HashSet<>())
        .add(plant);
  }

  public void remove(WaylockBlockEntity plant) {
    long key = ChunkPos.asLong(plant.getBlockPos());
    Set<WaylockBlockEntity> plants = byChunk.get(key);
    if (plants != null && plants.remove(plant) && plants.isEmpty()) byChunk.remove(key);
  }

  // Direct travel by Idol or Homestead Brew bypasses interception.
  public static boolean randomTeleport(Entity entity, Vec3 destination, Function<Vec3, Boolean> move) {
    return intercept(entity, destination, move, Boolean.TRUE::equals);
  }

  public static Entity pearl(
      Entity owner, DimensionTransition transition, Function<DimensionTransition, Entity> move) {
    if (owner.level() != transition.newLevel()) return move.apply(transition);
    return intercept(
        owner,
        transition.pos(),
        target ->
            move.apply(
                target.equals(transition.pos())
                    ? transition
                    : new DimensionTransition(
                        transition.newLevel(),
                        target,
                        transition.speed(),
                        transition.yRot(),
                        transition.xRot(),
                        transition.missingRespawnBlock(),
                        transition.postDimensionTransition())),
        result -> result != null);
  }

  private static <T> T intercept(
      Entity entity, Vec3 destination, Function<Vec3, T> move, Predicate<T> succeeded) {
    if (!(entity.level() instanceof ServerLevel level) || !level.getServer().isSameThread()) {
      return move.apply(destination);
    }
    WaylockField field = of(level);
    if (field.byChunk.isEmpty() || field.redirecting.contains(entity))
      return move.apply(destination);

    Vec3 origin = entity.position();
    WaylockBlockEntity plant = field.closest(level, origin, destination);
    if (plant == null) return move.apply(destination);
    Vec3 landing = safeLanding(level, entity, plant.getBlockPos());
    if (landing == null) return move.apply(destination);

    field.redirecting.add(entity);
    try {
      T result = move.apply(landing);
      if (succeeded.test(result)
          && !entity.isRemoved()
          && entity.level() == level
          && entity.position().distanceToSqr(landing) < 1.0E-6
          && !origin.equals(entity.position())) {
        plant.intercepted(level);
      }
      return result;
    } finally {
      field.redirecting.remove(entity);
    }
  }

  private @Nullable WaylockBlockEntity closest(ServerLevel level, Vec3 origin, Vec3 destination) {
    int radius = HexaliaConfig.waylockRadius();
    double best = Double.POSITIVE_INFINITY;
    WaylockBlockEntity selected = null;
    // Two small chunk windows, even when the endpoints are thousands of blocks apart.
    for (Vec3 endpoint : new Vec3[] {origin, destination}) {
      int maxX = SectionPos.blockToSectionCoord(endpoint.x + radius);
      int maxZ = SectionPos.blockToSectionCoord(endpoint.z + radius);
      for (int x = SectionPos.blockToSectionCoord(endpoint.x - radius); x <= maxX; x++) {
        for (int z = SectionPos.blockToSectionCoord(endpoint.z - radius); z <= maxZ; z++) {
          Set<WaylockBlockEntity> plants = byChunk.get(ChunkPos.asLong(x, z));
          if (plants == null || level.getChunkSource().getChunkNow(x, z) == null) continue;
          for (WaylockBlockEntity plant : plants) {
            if (!plant.isActive()) continue;
            BlockPos pos = plant.getBlockPos();
            if (pos.distToCenterSqr(endpoint) > radius * radius) continue;
            double distance = pos.distToCenterSqr(destination);
            if (distance < best
                || (distance == best
                    && selected != null
                    && pos.compareTo(selected.getBlockPos()) < 0)) {
              selected = plant;
              best = distance;
            }
          }
        }
      }
    }
    return selected;
  }

  public static @Nullable Vec3 safeLanding(ServerLevel level, Entity entity, BlockPos anchor) {
    Vec3 stationary = null;
    for (int dy : new int[] {0, 1, -1}) {
      for (Direction side : Direction.Plane.HORIZONTAL) {
        BlockPos beside = anchor.above(dy).relative(side);
        for (BlockPos feet : new BlockPos[] {beside, beside.relative(side.getClockWise())}) {
          Vec3 target = Vec3.atBottomCenterOf(feet);
          AABB box = entity.getBoundingBox().move(target.subtract(entity.position()));
          if (!safe(level, entity, box)) continue;
          if (!target.equals(entity.position())) return target;
          stationary = target;
        }
      }
    }
    return stationary;
  }

  public static boolean collisionChunksLoaded(ServerLevel level, AABB box) {
    // Include the margin inspected by vanilla's collision iterator without requesting any chunks.
    for (int x = SectionPos.blockToSectionCoord(box.minX - 1);
        x <= SectionPos.blockToSectionCoord(box.maxX + 1);
        x++) {
      for (int z = SectionPos.blockToSectionCoord(box.minZ - 1);
          z <= SectionPos.blockToSectionCoord(box.maxZ + 1);
          z++) {
        if (level.getChunkSource().getChunkNow(x, z) == null) return false;
      }
    }
    return true;
  }

  private static boolean safe(ServerLevel level, Entity entity, AABB box) {
    if (box.minY <= level.getMinBuildHeight()
        || box.maxY > level.getMaxBuildHeight()
        || !level.getWorldBorder().isWithinBounds(box.minX, box.minZ)
        || !level.getWorldBorder().isWithinBounds(box.maxX, box.maxZ)) return false;

    if (!collisionChunksLoaded(level, box)) return false;
    if (!level.noCollision(entity, box)
        || !level
            .getEntities(entity, box, other -> other.isAlive() && !other.isSpectator())
            .isEmpty()) {
      return false;
    }
    BlockPos floor = BlockPos.containing(box.minX, box.minY, box.minZ).below();
    BlockPos top = BlockPos.containing(box.maxX - 1.0E-6, box.maxY - 1.0E-6, box.maxZ - 1.0E-6);
    for (BlockPos pos : BlockPos.betweenClosed(floor, top)) {
      BlockState state = level.getBlockState(pos);
      if (pos.getY() == floor.getY()) {
        if (!state.isCollisionShapeFullBlock(level, pos)
            || !state.getFluidState().isEmpty()
            || state.is(Blocks.MAGMA_BLOCK)
            || state.is(Blocks.CACTUS)
            || state.is(BlockTags.CAMPFIRES)
            || state.is(Blocks.POWDER_SNOW)
            || state.is(Blocks.WITHER_ROSE)) return false;
      } else if (!state.isAir()) {
        return false;
      }
    }
    return true;
  }
}
