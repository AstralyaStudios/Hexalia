package net.astralya.hexalia.worldgen.gen.foliage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class WillowFoliagePlacer extends FoliagePlacer {
  public static final MapCodec<WillowFoliagePlacer> CODEC =
      RecordCodecBuilder.mapCodec(
          instance -> foliagePlacerParts(instance).apply(instance, WillowFoliagePlacer::new));

  public WillowFoliagePlacer(IntProvider radius, IntProvider offset) {
    super(radius, offset);
  }

  @Override
  protected FoliagePlacerType<?> type() {
    return ModFoliagePlacers.WILLOW.get();
  }

  @Override
  protected void createFoliage(
      LevelSimulatedReader level,
      FoliageSetter setter,
      RandomSource random,
      TreeConfiguration config,
      int trunkHeight,
      FoliageAttachment attachment,
      int foliageHeight,
      int radius,
      int offset) {
    BlockPos center = attachment.pos().above(offset);
    boolean leader = attachment.radiusOffset() < 0;
    int width = leader ? 2 : Math.max(2, radius - random.nextInt(2));
    placeLeavesRow(level, setter, random, config, center, width - 1, 1, false);
    placeLeavesRow(level, setter, random, config, center, width, 0, false);

    // The leader is higher than the branch tips and carries only the crown.
    if (leader) {
      return;
    }

    // Branch tips send down distinct strands from the edges of their clusters.
    for (int x = -width; x <= width; x++) {
      for (int z = -width; z <= width; z++) {
        int distance = Math.abs(x) + Math.abs(z);
        int supportDistance = distance + Math.abs(offset);
        if (distance == 0 || supportDistance > 4 || random.nextInt(4) != 0) {
          continue;
        }
        BlockPos anchor = center.offset(x, 0, z);
        if (!setter.isSet(anchor)) {
          continue;
        }

        // Keep the tip within the six-block leaf support distance.
        int maxLength = Math.min(trunkHeight - 3, 6 - supportDistance);
        int length = Math.min(2 + random.nextInt(4), maxLength);
        for (int depth = 1; depth <= length; depth++) {
          BlockPos pos = anchor.below(depth);
          if (!setter.isSet(pos) && !tryPlaceLeaf(level, setter, random, config, pos)) {
            break;
          }
        }
      }
    }
  }

  @Override
  public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
    return 2;
  }

  @Override
  protected boolean shouldSkipLocation(
      RandomSource random, int x, int y, int z, int radius, boolean doubleTrunk) {
    return x * x + z * z > radius * radius + 1
        || (x + z > radius && random.nextInt(4) == 0);
  }
}
