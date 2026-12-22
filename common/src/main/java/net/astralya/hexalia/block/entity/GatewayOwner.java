package net.astralya.hexalia.block.entity;

import java.util.UUID;
import net.astralya.hexalia.block.GatewayRegistry;
import net.astralya.hexalia.block.VeilrootGatewayBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GatewayOwner extends BlockEntity {
  private UUID owner;

  public GatewayOwner(BlockPos pos, BlockState state) {
    super(ModBlockEntityTypes.GATEWAY.get(), pos, state);
  }

  public void setOwner(UUID owner) {
    this.owner = owner;
    register();
    setChanged();
  }

  public UUID owner() {
    return owner;
  }

  @Override
  public void setLevel(Level level) {
    super.setLevel(level);
    register();
  }

  public void register() {
    if (owner != null && level instanceof ServerLevel server) {
      GatewayRegistry.get(server).register(worldPosition, owner, getBlockState().getValue(VeilrootGatewayBlock.AFFINITY));
    }
  }

  public boolean hasOwner() {
    return owner != null;
  }

  public boolean isOwner(UUID player) {
    return player.equals(owner);
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    if (owner != null) tag.putUUID("Owner", owner);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
  }
}
