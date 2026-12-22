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
    if (attachment.radiusOffset() > 0) {
      // Raised inner clusters bridge the gap between the crown and the branch tips.
      int lift = 1 + random.nextInt(2);
      placeLeavesRow(level, setter, random, config, center, 2, lift, false);
      placeLeavesRow(level, setter, random, config, center, 1, lift - 1, false);
      placeLeavesRow(level, setter, random, config, center, 1, lift + 1, false);
      return;
    }

    boolean leader = attachment.radiusOffset() < 0;
    int width = leader ? 2 : Math.max(2, radius - random.nextInt(2));
    int lift = leader ? 0 : random.nextInt(2);
    placeLeavesRow(level, setter, random, config, center, width, lift, false);
    placeLeavesRow(level, setter, random, config, center, width - 1, lift + 1, false);
    if (leader || random.nextBoolean()) {
      placeLeavesRow(level, setter, random, config, center, 1, lift + 2, false);
    }
    if (lift > 0) {
      placeLeavesRow(level, setter, random, config, center, width - 1, 0, false);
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
