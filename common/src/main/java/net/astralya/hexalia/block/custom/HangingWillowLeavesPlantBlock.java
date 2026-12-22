package net.astralya.hexalia.block.custom;

import com.mojang.serialization.MapCodec;
import net.astralya.hexalia.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;

public class HangingWillowLeavesPlantBlock extends GrowingPlantBodyBlock {
  public static final MapCodec<HangingWillowLeavesPlantBlock> CODEC =
      simpleCodec(HangingWillowLeavesPlantBlock::new);

  public HangingWillowLeavesPlantBlock(Properties properties) {
    super(properties, Direction.DOWN, HangingWillowLeavesBlock.SHAPE, false);
  }

  @Override
  protected MapCodec<HangingWillowLeavesPlantBlock> codec() {
    return CODEC;
  }

  @Override
  protected GrowingPlantHeadBlock getHeadBlock() {
    return (GrowingPlantHeadBlock) ModBlocks.HANGING_WILLOW_LEAVES.get();
  }

  @Override
  protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    return level.getBlockState(pos.above()).is(ModBlocks.WILLOW_LEAVES.get())
        || super.canSurvive(state, level, pos);
  }
}
