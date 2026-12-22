package net.astralya.hexalia.worldgen.gen.trunk;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public class CottonwoodTrunkPlacer extends TrunkPlacer {
  public static final MapCodec<CottonwoodTrunkPlacer> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              trunkPlacerParts(instance)
                  .and(
                      instance.group(
                          IntProvider.codec(1, 3)
                              .fieldOf("side_branch_count")
                              .forGetter(placer -> placer.sideBranchCount),
                          IntProvider.codec(2, 5)
                              .fieldOf("side_branch_length")
                              .forGetter(placer -> placer.sideBranchLength)))
                  .apply(instance, CottonwoodTrunkPlacer::new));

  private final IntProvider sideBranchCount;
  private final IntProvider sideBranchLength;

  public CottonwoodTrunkPlacer(
      int baseHeight,
      int heightRandA,
      int heightRandB,
      IntProvider sideBranchCount,
      IntProvider sideBranchLength) {
    super(baseHeight, heightRandA, heightRandB);
    this.sideBranchCount = sideBranchCount;
    this.sideBranchLength = sideBranchLength;
  }

  @Override
  protected TrunkPlacerType<?> type() {
    return ModTrunkPlacers.COTTONWOOD.get();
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

    int cornerX = random.nextInt(2);
    int cornerZ = random.nextInt(2);
    BlockPos stem = origin.offset(cornerX, 0, cornerZ);
    for (int x = 0; x <= 1; x++) {
      for (int z = 0; z <= 1; z++) {
        BlockPos foot = origin.offset(x, 0, z);
        setDirtAt(level, setter, random, foot.below(), config);
        if (!foot.equals(stem)) {
          int taper = Math.min(height, 2 + random.nextInt(2));
          for (int y = 0; y < taper; y++) {
            placeLog(level, setter, random, foot.above(y), config);
          }
        }
      }
    }

    int fork = Math.min(height - 1, Math.max(3, height - 5));
    for (int y = 0; y <= fork; y++) {
      placeLog(level, setter, random, stem.above(y), config);
    }

    List<Direction> directions = Direction.Plane.HORIZONTAL.shuffledCopy(random);
    Direction lean = directions.getFirst();
    BlockPos leader = stem.above(fork);
    for (int y = fork + 1; y < height; y++) {
      if (y == fork + 2 || (y == height - 1 && random.nextBoolean())) {
        BlockPos bend = leader.relative(lean);
        if (placeHorizontalLog(level, setter, random, bend, config, lean)) {
          leader = bend;
        }
      }
      BlockPos next = leader.above();
      if (!placeLog(level, setter, random, next, config)) {
        break;
      }
      leader = next;
    }
    crowns.add(new FoliageAttachment(leader, 0, false));

    if (height < 5) {
      return crowns;
    }

    int branchCount = sideBranchCount.sample(random);
    for (int i = 1; i <= branchCount; i++) {
      Direction direction = directions.get(i);
      BlockPos tip = stem.above(Math.max(3, fork - random.nextInt(2)));
      int length = sideBranchLength.sample(random);
      int turn = 2 + random.nextInt(length - 1);
      for (int step = 0; step < length; step++) {
        Direction heading = step == turn ? direction.getClockWise() : direction;
        BlockPos next = tip.relative(heading);
        if (!placeHorizontalLog(level, setter, random, next, config, heading)) {
          break;
        }
        tip = next;
        if (tip.getY() < origin.getY() + height - 2 && (step != 0 || random.nextBoolean())) {
          BlockPos raised = tip.above();
          if (placeLog(level, setter, random, raised, config)) {
            tip = raised;
          }
        }
      }
      int reach = Math.abs(tip.getX() - stem.getX()) + Math.abs(tip.getZ() - stem.getZ());
      if (reach >= 2) {
        crowns.add(new FoliageAttachment(tip, 0, false));
      }
    }
    return crowns;
  }

  private boolean placeHorizontalLog(
      LevelSimulatedReader level,
      BiConsumer<BlockPos, BlockState> setter,
      RandomSource random,
      BlockPos pos,
      TreeConfiguration config,
      Direction direction) {
    return placeLog(
        level,
        setter,
        random,
        pos,
        config,
        state -> state.trySetValue(BlockStateProperties.AXIS, direction.getAxis()));
  }
}
