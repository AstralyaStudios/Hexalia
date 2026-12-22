package net.astralya.hexalia.worldgen.gen.decorator;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.block.custom.CatkinBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class CatkinTreeDecorator extends TreeDecorator {
  public static final MapCodec<CatkinTreeDecorator> CODEC =
      MapCodec.unit(new CatkinTreeDecorator());

  @Override
  protected TreeDecoratorType<?> type() {
    return ModTreeDecorators.CATKIN.get();
  }

  @Override
  public void place(Context context) {
    if (context.logs().isEmpty()) {
      return;
    }

    RandomSource random = context.random();
    BlockPos trunkBase = context.logs().getFirst();
    Set<BlockPos> candidates = new HashSet<>();
    List<Candidate> order = new ArrayList<>();
    for (BlockPos leaf : context.leaves()) {
      BlockPos target = leaf.below();
      if (!hasHangingSpace(context, target)
          || !context.level().isStateAtPosition(leaf, CatkinBlock::isCottonwoodFoliage)) {
        continue;
      }

      for (Direction direction : Direction.Plane.HORIZONTAL) {
        if (context.isAir(leaf.relative(direction))) {
          int reach =
              Math.abs(leaf.getX() - trunkBase.getX()) + Math.abs(leaf.getZ() - trunkBase.getZ());
          // Randomize ordering while favoring lower leaves farther from the trunk.
          float priority = reach - (leaf.getY() - trunkBase.getY()) + random.nextFloat() * 6;
          order.add(new Candidate(target, priority));
          candidates.add(target);
          break;
        }
      }
    }

    order.sort(Comparator.comparingDouble(Candidate::priority).reversed());
    List<BlockPos> placed = new ArrayList<>();
    int max = 5 + random.nextInt(3);
    for (Candidate candidate : order) {
      if (placed.size() == max) {
        break;
      }

      BlockPos seed = candidate.pos();
      if (!hasHangingSpace(context, seed)
          || placed.stream().anyMatch(pos -> pos.distManhattan(seed) < 3)) {
        continue;
      }

      int clusterSize = random.nextInt(5) == 0 ? 2 + random.nextInt(3) : 1;
      clusterSize = Math.min(clusterSize, max - placed.size());
      List<BlockPos> cluster = new ArrayList<>();
      BlockPos target = seed;
      for (int i = 0; i < clusterSize && target != null; i++) {
        context.setBlock(target, ModBlocks.COTTONWOOD_CATKIN.get().defaultBlockState());
        cluster.add(target);
        target = i + 1 < clusterSize ? nextInCluster(context, target, candidates, placed) : null;
      }
      placed.addAll(cluster);
    }
  }

  private static BlockPos nextInCluster(
      Context context, BlockPos pos, Set<BlockPos> candidates, List<BlockPos> placed) {
    for (Direction direction : Direction.Plane.HORIZONTAL.shuffledCopy(context.random())) {
      BlockPos neighbor = pos.relative(direction);
      if (candidates.contains(neighbor)
          && hasHangingSpace(context, neighbor)
          && placed.stream().noneMatch(other -> other.distManhattan(neighbor) < 3)) {
        return neighbor;
      }
    }
    return null;
  }

  private static boolean hasHangingSpace(Context context, BlockPos pos) {
    return context.isAir(pos) && context.isAir(pos.below());
  }

  private record Candidate(BlockPos pos, float priority) {}
}
