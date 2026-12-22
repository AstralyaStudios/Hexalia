package net.astralya.hexalia.block.entity.custom;

import net.astralya.hexalia.HexaliaConfig;
import net.astralya.hexalia.block.custom.WaylockBlock;
import net.astralya.hexalia.block.entity.ModBlockEntityTypes;
import net.astralya.hexalia.gameplay.enchantedplant.WaylockField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WaylockBlockEntity extends BlockEntity {
  private int charges;
  private long nextChargeTime;

  public WaylockBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntityTypes.WAYLOCK.get(), pos, state);
  }

  @Override
  public void clearRemoved() {
    super.clearRemoved();
    if (level instanceof ServerLevel server) {
      WaylockField.of(server).add(this);
    }
  }

  @Override
  public void setRemoved() {
    if (level instanceof ServerLevel server) {
      WaylockField.of(server).remove(this);
    }
    super.setRemoved();
  }

  public boolean isActive() {
    return !isRemoved() && getBlockState().getValue(WaylockBlock.ACTIVE);
  }

  public void intercepted(ServerLevel server) {
    if (!isActive()) return;
    server.playSound(
        null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.5F, 1.3F);
    long now = server.getGameTime();
    boolean canCharge = !getBlockState().getValue(WaylockBlock.FILLED) && now >= nextChargeTime;
    boolean ready = canCharge && charges + 1 >= HexaliaConfig.waylockRequiredInterceptions();
    WaylockBlock.interceptionBurst(server, worldPosition, getBlockState(), ready);
    if (!canCharge) return;

    nextChargeTime = now + HexaliaConfig.waylockCooldown();
    charges++;
    if (ready) {
      server.setBlockAndUpdate(worldPosition, getBlockState().setValue(WaylockBlock.FILLED, true));
    }
    setChanged();
  }

  public void harvest(ServerLevel server) {
    charges = 0;
    server.setBlockAndUpdate(worldPosition, getBlockState().setValue(WaylockBlock.FILLED, false));
    setChanged();
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.putInt("Charges", charges);
    tag.putLong("NextChargeTime", nextChargeTime);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    charges = tag.getInt("Charges");
    nextChargeTime = tag.getLong("NextChargeTime");
  }
}
