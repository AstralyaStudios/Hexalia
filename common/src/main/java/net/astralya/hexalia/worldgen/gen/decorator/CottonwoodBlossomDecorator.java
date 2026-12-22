package net.astralya.hexalia.worldgen.gen.decorator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.astralya.hexalia.block.ModBlocks;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class CottonwoodBlossomDecorator extends TreeDecorator {
  public static final MapCodec<CottonwoodBlossomDecorator> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 1.0F)
                          .fieldOf("fraction")
                          .forGetter(decorator -> decorator.fraction))
                  .apply(instance, CottonwoodBlossomDecorator::new));

  private final float fraction;

  public CottonwoodBlossomDecorator(float fraction) {
    this.fraction = fraction;
  }

  @Override
  protected TreeDecoratorType<?> type() {
    return ModTreeDecorators.COTTONWOOD_BLOSSOM.get();
  }

  @Override
  public void place(Context context) {
    RandomSource random = context.random().fork();
    List<BlockPos> candidates = new ArrayList<>();
    for (BlockPos pos : context.leaves()) {
      if (context.level().isStateAtPosition(
          pos, state -> state.is(ModBlocks.COTTONWOOD_LEAVES.get()))) {
        candidates.add(pos);
      }
    }

    int budget = Math.round(candidates.size() * fraction);
    Util.shuffle(candidates, random);
    Set<BlockPos> flowering = new HashSet<>();
    Set<BlockPos> paired = new HashSet<>();
    Direction[] directions = Direction.values();
    for (BlockPos pos : candidates) {
      if (flowering.size() == budget) {
        break;
      }

      BlockPos adjacentBlossom = null;
      boolean wouldFormCluster = false;
      for (Direction direction : directions) {
        BlockPos neighbor = pos.relative(direction);
        if (flowering.contains(neighbor)) {
          if (adjacentBlossom != null || paired.contains(neighbor)) {
            wouldFormCluster = true;
            break;
          }
          adjacentBlossom = neighbor;
        }
      }

      // Most blossoms stand alone. A pair cannot connect to another blossom.
      if (wouldFormCluster || (adjacentBlossom != null && random.nextInt(16) != 0)) {
        continue;
      }
      if (adjacentBlossom != null) {
        paired.add(adjacentBlossom);
        paired.add(pos);
      }
      flowering.add(pos);

      boolean waterlogged =
          context.level().isStateAtPosition(pos, state -> state.getValue(LeavesBlock.WATERLOGGED));
      context.setBlock(
          pos,
          ModBlocks.FLOWERING_COTTONWOOD_LEAVES
              .get()
              .defaultBlockState()
              .setValue(LeavesBlock.WATERLOGGED, waterlogged));
    }
  }
}
