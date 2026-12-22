package net.astralya.hexalia.worldgen.gen.decorator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.block.custom.PaleMushroomBlock;
import net.astralya.hexalia.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class WillowTreeDecorator extends TreeDecorator {
  public static final MapCodec<WillowTreeDecorator> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0, 1)
                          .fieldOf("strand_chance")
                          .forGetter(d -> d.strandChance),
                      Codec.floatRange(0, 1).fieldOf("patch_chance").forGetter(d -> d.patchChance),
                      Codec.floatRange(0, 1)
                          .fieldOf("mushroom_chance")
                          .forGetter(d -> d.mushroomChance))
                  .apply(instance, WillowTreeDecorator::new));

  private final float strandChance;
  private final float patchChance;
  private final float mushroomChance;

  public WillowTreeDecorator(float strandChance, float patchChance, float mushroomChance) {
    this.strandChance = strandChance;
    this.patchChance = patchChance;
    this.mushroomChance = mushroomChance;
  }

  @Override
  protected TreeDecoratorType<?> type() {
    return ModTreeDecorators.WILLOW.get();
  }

  @Override
  public void place(Context context) {
    if (context.logs().isEmpty() || !(context.level() instanceof LevelReader level)) return;
    RandomSource random = context.random();
    int baseY = context.logs().getFirst().getY();
    boolean hasRootMushroom = false;
    for (BlockPos log : context.logs()) {
      if (log.getY() > baseY + 3) break;
      if (!level.getBlockState(log).is(ModTags.Blocks.WILLOW_LOGS)) continue;
      BlockPos top = log.above();
      if (context.isAir(top)) {
        if (!hasRootMushroom && random.nextFloat() < mushroomChance * 3) {
          hasRootMushroom = placeCover(context, level, top, true);
        } else if (shouldPlaceMoss(level, top, random)) {
          placeCover(context, level, top, false);
        }
      }
      if (log.getY() > baseY + 1 || level.getBlockState(log.below()).is(BlockTags.LOGS)) continue;
      for (Direction side : Direction.Plane.HORIZONTAL) {
        if (random.nextFloat() >= patchChance) continue;
        BlockPos seed = log.relative(side);
        if (!placeGroundCover(context, level, seed)) continue;
        for (Direction neighbor : Direction.Plane.HORIZONTAL) {
          if (random.nextFloat() < 0.35F) {
            placeGroundCover(context, level, seed.relative(neighbor));
          }
        }
      }
    }

    for (BlockPos leaf : context.leaves()) {
      if (!level.getBlockState(leaf).is(ModBlocks.WILLOW_LEAVES.get())
          || !context.isAir(leaf.below())
          || !context.isAir(leaf.below(2))) continue;
      boolean edge = false;
      for (Direction side : Direction.Plane.HORIZONTAL) {
        if (context.isAir(leaf.relative(side))) {
          edge = true;
          break;
        }
      }
      if (random.nextFloat() >= (edge ? strandChance : strandChance * 0.2F)) continue;

      int length = edge ? 4 + random.nextInt(3) : 3 + random.nextInt(2);
      if (random.nextInt(10) == 0) length = 2;
      int depth = 2;
      while (depth < length && context.isAir(leaf.below(depth + 1))) depth++;
      for (int i = 1; i < depth; i++) {
        context.setBlock(
            leaf.below(i), ModBlocks.HANGING_WILLOW_LEAVES_PLANT.get().defaultBlockState());
      }
      // Limit further growth to keep gaps between curtains.
      context.setBlock(
          leaf.below(depth),
          ModBlocks.HANGING_WILLOW_LEAVES
              .get()
              .defaultBlockState()
              .setValue(GrowingPlantHeadBlock.AGE, random.nextInt(4) == 0 ? 24 : 25));
    }
  }

  private boolean shouldPlaceMoss(LevelReader level, BlockPos pos, RandomSource random) {
    for (Direction side : Direction.Plane.HORIZONTAL) {
      if (level.getBlockState(pos.relative(side)).is(Blocks.MOSS_CARPET)) {
        return random.nextFloat() < 0.9F;
      }
    }
    return random.nextFloat() < 0.7F;
  }

  private boolean placeGroundCover(Context context, LevelReader level, BlockPos center) {
    for (int dy : new int[] {0, -1, 1}) {
      BlockPos pos = center.above(dy);
      if (!context.isAir(pos)) continue;
      BlockState soil = level.getBlockState(pos.below());
      if (!soil.is(BlockTags.DIRT) && !soil.is(BlockTags.MUSHROOM_GROW_BLOCK)) continue;
      if (!soil.getFluidState().isEmpty()) continue;

      return placeCover(context, level, pos, context.random().nextFloat() < mushroomChance);
    }
    return false;
  }

  private boolean placeCover(Context context, LevelReader level, BlockPos pos, boolean mushroom) {
    BlockState cover = Blocks.MOSS_CARPET.defaultBlockState();
    if (mushroom) {
      RandomSource random = context.random();
      BlockState cluster =
          ModBlocks.PALE_MUSHROOM.get().defaultBlockState()
              .setValue(PaleMushroomBlock.AMOUNT, 1 + random.nextInt(4))
              .setValue(PaleMushroomBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
      if (cluster.canSurvive(level, pos)) cover = cluster;
    }
    if (!cover.canSurvive(level, pos)) return false;
    context.setBlock(pos, cover);
    return true;
  }
}
