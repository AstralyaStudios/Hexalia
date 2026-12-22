package net.astralya.hexalia.block.custom;

import net.astralya.hexalia.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CatkinBlock extends Block {

  public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
  public static final VoxelShape SHAPE = Shapes.or(Shapes.box(0, 0.875, 0, 1, 1.0625, 1));

  public CatkinBlock(Properties pProperties) {
    super(pProperties);
  }

  @Override
  public RenderShape getRenderShape(BlockState pState) {
    return RenderShape.MODEL;
  }

  @Override
  public VoxelShape getShape(
      BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return SHAPE;
  }

  @Override
  public boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos) {
    return isCottonwoodFoliage(pLevel.getBlockState(pPos.above()));
  }

  public static boolean isCottonwoodFoliage(BlockState state) {
    return state.is(ModBlocks.COTTONWOOD_LEAVES.get())
        || state.is(ModBlocks.FLOWERING_COTTONWOOD_LEAVES.get());
  }

  @Override
  public BlockState updateShape(
      BlockState pState,
      Direction pDirection,
      BlockState pNeighborState,
      LevelAccessor pLevel,
      BlockPos pPos,
      BlockPos pNeighborPos) {
    if (!pState.canSurvive(pLevel, pPos)) {
      return Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(pState, pDirection, pNeighborState, pLevel, pPos, pNeighborPos);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
    pBuilder.add(HANGING);
  }
}
