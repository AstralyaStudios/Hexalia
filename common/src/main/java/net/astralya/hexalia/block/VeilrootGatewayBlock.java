package net.astralya.hexalia.block;

import net.astralya.hexalia.block.entity.GatewayOwner;
import net.astralya.hexalia.item.ModItems;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.astralya.hexalia.particle.ModParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

public class VeilrootGatewayBlock extends Block implements EntityBlock {
  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
  public static final BooleanProperty UPPER = BooleanProperty.create("upper");
  public static final IntegerProperty AFFINITY = IntegerProperty.create("affinity", 0, 2);

  public VeilrootGatewayBlock(Properties properties) {
    super(properties);
    registerDefaultState(defaultBlockState().setValue(UPPER, false).setValue(AFFINITY, 0));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, UPPER, AFFINITY);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return state.getValue(UPPER) ? null : new GatewayOwner(pos, state);
  }

  @Override
  protected BlockState updateShape(BlockState state, Direction side, BlockState neighbor,
      LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
    if (level.isClientSide()) return state;
    boolean upper = state.getValue(UPPER);
    if (side == state.getValue(FACING).getOpposite() && !neighbor.is(BlockTags.LOGS)
        || side == (upper ? Direction.DOWN : Direction.UP) && !(neighbor.is(this)
        && neighbor.getValue(UPPER) != upper && neighbor.getValue(FACING) == state.getValue(FACING))) {
      return Blocks.AIR.defaultBlockState();
    }
    return state;
  }

  @Override
  protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
    // Only a completed gateway has an owner, and only its lower half holds that record.
    boolean recover = !level.isClientSide && !replacement.is(this) && !state.getValue(UPPER)
        && level.getBlockEntity(pos) instanceof GatewayOwner owner && owner.hasOwner();
    if (level instanceof net.minecraft.server.level.ServerLevel server && !replacement.is(this) && !state.getValue(UPPER)) {
      GatewayRegistry.get(server).remove(pos);
    }
    super.onRemove(state, level, pos, replacement, moving);
    if (recover) {
      ItemEntity veilroot = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
          new ItemStack(ModItems.VEILROOT.get()));
      veilroot.setDefaultPickUpDelay();
      level.addFreshEntity(veilroot);
    }
  }

  @Override
  protected void entityInside(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    if (entity instanceof net.minecraft.server.level.ServerPlayer player
        && getShape(state, level, pos, CollisionContext.empty()).bounds().move(pos).intersects(player.getBoundingBox())) {
      GatewayTravel.enter(player, state.getValue(UPPER) ? pos.below() : pos);
    }
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    Direction facing = state.getValue(FACING);
    double centerX = pos.getX() + 0.5 - facing.getStepX() * 0.49;
    double centerZ = pos.getZ() + 0.5 - facing.getStepZ() * 0.49;
    if (!state.getValue(UPPER) && random.nextInt(100) == 0) {
      level.playLocalSound(centerX, pos.getY() + 1, centerZ, SoundEvents.PORTAL_AMBIENT,
          SoundSource.BLOCKS, 0.5F, 0.8F + random.nextFloat() * 0.4F, false);
    }

    for (int i = 0; i < 4; i++) {
      double across = random.nextDouble() - 0.5;
      double along = (random.nextDouble() - 0.5) * 0.5;
      double outward = random.nextDouble() * 2;
      level.addParticle(ModParticleTypes.VEILROOT_PORTAL.get(),
          centerX + across * facing.getStepZ() + 0.25 * facing.getStepX(),
          pos.getY() + random.nextDouble(),
          centerZ + across * facing.getStepX() + 0.25 * facing.getStepZ(),
          outward * facing.getStepX() + along * facing.getStepZ(),
          (random.nextDouble() - 0.5) * 0.5,
          outward * facing.getStepZ() + along * facing.getStepX());
    }
  }

  @Override
  protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return switch (state.getValue(FACING)) {
      case NORTH -> box(0, 0, 15, 16, 16, 16);
      case SOUTH -> box(0, 0, 0, 16, 16, 1);
      case EAST -> box(0, 0, 0, 1, 16, 16);
      default -> box(15, 0, 0, 16, 16, 16);
    };
  }
}
