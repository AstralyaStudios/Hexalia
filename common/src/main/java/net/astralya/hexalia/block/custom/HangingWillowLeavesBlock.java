package net.astralya.hexalia.block.custom;

import com.mojang.serialization.MapCodec;
import net.astralya.hexalia.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HangingWillowLeavesBlock extends GrowingPlantHeadBlock {
  public static final MapCodec<HangingWillowLeavesBlock> CODEC =
      simpleCodec(HangingWillowLeavesBlock::new);
  static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

  public HangingWillowLeavesBlock(Properties properties) {
    super(properties, Direction.DOWN, SHAPE, false, 0.1D);
  }

  @Override
  protected MapCodec<HangingWillowLeavesBlock> codec() {
    return CODEC;
  }

  @Override
  protected Block getBodyBlock() {
    return ModBlocks.HANGING_WILLOW_LEAVES_PLANT.get();
  }

  @Override
  protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    return level.getBlockState(pos.above()).is(ModBlocks.WILLOW_LEAVES.get())
        || super.canSurvive(state, level, pos);
  }

  @Override
  protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
    return 1;
  }

  @Override
  protected boolean canGrowInto(BlockState state) {
    return state.isAir();
  }
}
