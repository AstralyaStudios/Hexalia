package net.astralya.hexalia.worldgen.gen.trunk;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.astralya.hexalia.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public class WillowTrunkPlacer extends TrunkPlacer {
  public static final MapCodec<WillowTrunkPlacer> CODEC =
      RecordCodecBuilder.mapCodec(
          instance -> trunkPlacerParts(instance).apply(instance, WillowTrunkPlacer::new));

  public WillowTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
    super(baseHeight, heightRandA, heightRandB);
  }

  @Override
  protected TrunkPlacerType<?> type() {
    return ModTrunkPlacers.WILLOW.get();
  }

  @Override
  public List<FoliageAttachment> placeTrunk(
      LevelSimulatedReader level,
      BiConsumer<BlockPos, BlockState> setter,
      RandomSource random,
      int height,
      BlockPos origin,
      TreeConfiguration config) {
    List<FoliageAttachment> crowns = new ArrayList<>();
    if (height == 0) {
      return crowns;
    }

    setDirtAt(level, setter, random, origin.below(), config);
    List<Direction> directions = Direction.Plane.HORIZONTAL.shuffledCopy(random);
    Direction lean = directions.getFirst();
    int bendHeight = 1 + random.nextInt(2);
    List<BlockPos> stem = new ArrayList<>();
    BlockPos trunk = origin;
    for (int y = 0; y < height; y++) {
      if (!placeLog(level, setter, random, trunk, config)) {
        break;
      }
      if (y == bendHeight) {
        BlockPos bend = trunk.relative(lean);
        if (placeHorizontalLog(level, setter, random, bend, config, lean)) {
          trunk = bend;
        }
      }
      stem.add(trunk);
      trunk = trunk.above();
    }
    if (stem.isEmpty()) {
      return crowns;
    }

    Direction side = random.nextBoolean() ? lean.getClockWise() : lean.getCounterClockWise();
    placeButtress(level, setter, origin, lean.getOpposite(), 2 + random.nextInt(2), true);
    placeButtress(level, setter, origin, side, 1 + random.nextInt(2), random.nextBoolean());
    if (random.nextInt(3) == 0) {
      placeButtress(level, setter, origin, lean, 1, false);
    }

    crowns.add(new FoliageAttachment(stem.getLast(), -1, false));
    if (stem.size() < 5) {
      return crowns;
    }

    int branchCount = 3 + random.nextInt(3);
    for (int i = 0; i < branchCount; i++) {
      Direction direction = directions.get(i % directions.size());
      int branchHeight =
          i == 4 ? stem.size() - 2 : Math.max(3, stem.size() - 3 - random.nextInt(2));
      BlockPos start = stem.get(branchHeight);
      BlockPos tip = start;
      int length = 4 + random.nextInt(2);
      int rise = 1 + random.nextInt(length - 2);
      Direction turn =
          random.nextBoolean() ? direction.getClockWise() : direction.getCounterClockWise();
      int turnStep = i == 4 ? 1 : length - 1;
      for (int step = 0; step < length; step++) {
        Direction heading = step == turnStep ? turn : direction;
        BlockPos next = tip.relative(heading);
        if (!placeHorizontalLog(level, setter, random, next, config, heading)) {
          break;
        }
        tip = next;
        if (step == 1) {
          crowns.add(new FoliageAttachment(tip, 1, false));
        }
        if (step == rise && placeLog(level, setter, random, tip.above(), config)) {
          tip = tip.above();
        }
      }
      if (tip.distManhattan(start) >= 3) {
        crowns.add(new FoliageAttachment(tip, 0, false));
      }
    }
    return crowns;
  }

  private void placeButtress(
      LevelSimulatedReader level,
      BiConsumer<BlockPos, BlockState> setter,
      BlockPos origin,
      Direction direction,
      int length,
      boolean raised) {
    BlockState wood = ModBlocks.WILLOW_WOOD.get().defaultBlockState();
    BlockState horizontal = wood.setValue(BlockStateProperties.AXIS, direction.getAxis());
    BlockPos root = origin;
    for (int step = 0; step < length; step++) {
      BlockPos next = root.relative(direction);
      if (!canPlaceRoot(level, next)) break;
      boolean descends = !hasSupport(level, next);
      if (descends
          && (root.getY() < origin.getY()
              || !canPlaceRoot(level, next.below())
              || !hasSupport(level, next.below()))) break;

      setter.accept(next, horizontal);
      if (descends) {
        // Keep the horizontal joint above the lower segment on sloping banks.
        next = next.below();
        setter.accept(next, wood);
      } else if (step == 0 && raised && canPlaceRoot(level, next.above())) {
        setter.accept(next.above(), wood);
      }
      root = next;
    }
  }

  private static boolean hasSupport(LevelSimulatedReader level, BlockPos pos) {
    BlockPos below = pos.below();
    return level.isStateAtPosition(
        below, state -> state.isFaceSturdy(EmptyBlockGetter.INSTANCE, below, Direction.UP));
  }

  private boolean canPlaceRoot(LevelSimulatedReader level, BlockPos pos) {
    return validTreePos(level, pos) || level.isStateAtPosition(pos, state -> state.is(Blocks.WATER));
  }

  private boolean placeHorizontalLog(
      LevelSimulatedReader level,
      BiConsumer<BlockPos, BlockState> setter,
      RandomSource random,
      BlockPos pos,
      TreeConfiguration config,
      Direction direction) {
    return placeLog(
        level, setter, random, pos, config,
        state -> state.trySetValue(BlockStateProperties.AXIS, direction.getAxis()));
  }
}
