package net.astralya.hexalia.item;

import static net.astralya.hexalia.block.VeilrootGatewayBlock.*;
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.block.entity.GatewayOwner;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class VeilrootItem extends Item {
  public VeilrootItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    var level = context.getLevel();
    var player = context.getPlayer();
    var log = context.getClickedPos();
    var side = context.getClickedFace();
    var lower = log.relative(side);
    if (player == null || !side.getAxis().isHorizontal() || level.isOutsideBuildHeight(lower.above())
        || !level.getBlockState(log).is(BlockTags.LOGS) || !level.getBlockState(log.above()).is(BlockTags.LOGS)
        || !level.isEmptyBlock(lower) || !level.isEmptyBlock(lower.above())) return InteractionResult.PASS;
    if (!level.isClientSide) {
      var state = ModBlocks.VEILROOT_GATEWAY.get().defaultBlockState().setValue(FACING, side);
      if (!level.setBlock(lower, state, 2)) return InteractionResult.FAIL;
      if (!level.setBlockAndUpdate(lower.above(), state.setValue(UPPER, true))
          || !(level.getBlockEntity(lower) instanceof GatewayOwner owner)) {
        level.removeBlock(lower, false);
        return InteractionResult.FAIL;
      }
      owner.setOwner(player.getUUID());
      context.getItemInHand().shrink(1);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }
}
