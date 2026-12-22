package net.astralya.hexalia.block.custom;

import com.mojang.serialization.MapCodec;
import net.astralya.hexalia.block.entity.custom.WaylockBlockEntity;
import net.astralya.hexalia.item.ModItems;
import net.astralya.hexalia.particle.custom.ColoredSporeParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public class WaylockBlock extends EnchantedPlantBlock implements EntityBlock {
  public static final MapCodec<WaylockBlock> CODEC = simpleCodec(WaylockBlock::new);
  public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
  public static final BooleanProperty FILLED = BooleanProperty.create("filled");

  private static final VoxelShape OUTLINE =
      Shapes.or(Block.box(3, 0, 3, 13, 9, 13), Block.box(0, 9, 0, 16, 24, 16));

  private static final ColoredSporeParticleOptions TEAL =
      new ColoredSporeParticleOptions(new Vector3f(93, 181, 166).div(255F));
  private static final ColoredSporeParticleOptions TURQUOISE =
      new ColoredSporeParticleOptions(new Vector3f(146, 214, 196).div(255F));

  public WaylockBlock(Properties properties) {
    super(properties);
    registerDefaultState(defaultBlockState().setValue(ACTIVE, false).setValue(FILLED, false));
  }

  @Override
  protected MapCodec<WaylockBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(ACTIVE, FILLED);
  }

  @Override
  protected VoxelShape getShape(
      BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    Vec3 offset = state.getOffset(level, pos);
    return OUTLINE.move(offset.x, offset.y, offset.z);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new WaylockBlockEntity(pos, state);
  }

  @Override
  protected ItemInteractionResult useItemOn(
      ItemStack stack,
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    boolean toggle = stack.is(ModItems.HEX_FOCUS.get());
    if (!toggle && !(state.getValue(FILLED) && stack.is(Items.GLASS_BOTTLE))) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    if (level instanceof ServerLevel server
        && server.getBlockEntity(pos) instanceof WaylockBlockEntity plant) {
      if (toggle) {
        server.setBlockAndUpdate(pos, state.cycle(ACTIVE));
        server.playSound(
            null,
            pos,
            SoundEvents.AMETHYST_BLOCK_CHIME,
            SoundSource.BLOCKS,
            0.8F,
            state.getValue(ACTIVE) ? 0.65F : 1.4F);
      } else {
        plant.harvest(server);
        player.setItemInHand(
            hand,
            ItemUtils.createFilledResult(
                stack, player, new ItemStack(ModItems.BOTTLE_OF_WARP_SAP.get())));
        server.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
      sporeBurst(server, pos, state, toggle ? TEAL : TURQUOISE, 6);
    }
    return ItemInteractionResult.SUCCESS;
  }

  public static void interceptionBurst(ServerLevel level, BlockPos pos, BlockState state, boolean ready) {
    Vec3 center = Vec3.atBottomCenterOf(pos).add(state.getOffset(level, pos)).add(0, 1.05, 0);
    level.sendParticles(
        ParticleTypes.PORTAL, center.x, center.y, center.z, ready ? 16 : 10, 0.25, 0.18, 0.25, 0.35);
  }

  private static void sporeBurst(
      ServerLevel level, BlockPos pos, BlockState state, ColoredSporeParticleOptions color, int count) {
    Vec3 center = Vec3.atBottomCenterOf(pos).add(state.getOffset(level, pos)).add(0, 1.05, 0);
    level.sendParticles(color, center.x, center.y, center.z, count, 0.25, 0.18, 0.25, 0.0015);
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    if (!state.getValue(ACTIVE)) return;

    Vec3 center = Vec3.atBottomCenterOf(pos).add(state.getOffset(level, pos));
    double angle = random.nextDouble() * Math.PI * 2;
    for (int i = 0; i < 3; i++) {
      double radius = 0.28 + random.nextDouble() * 0.47;
      double x = Math.cos(angle);
      double z = Math.sin(angle);
      level.addParticle(
          random.nextBoolean() ? TURQUOISE : TEAL,
          center.x + x * radius,
          center.y + 0.12 + (i + random.nextDouble()) * 0.43,
          center.z + z * radius,
          -z * 0.001,
          0.001 + random.nextDouble() * 0.0015,
          x * 0.001);
      angle += Math.PI * 2 / 3;
    }
  }
}
