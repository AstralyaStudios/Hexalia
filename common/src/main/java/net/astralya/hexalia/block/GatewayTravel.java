package net.astralya.hexalia.block;

import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.astralya.hexalia.HexaliaConfig;
import net.astralya.hexalia.block.entity.GatewayOwner;
import net.astralya.hexalia.particle.ModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class GatewayTravel {
  private static final class Contact {
    int lastTouch = -2;
    int cooldownUntil;
  }

  private static final WeakHashMap<ServerPlayer, Contact> contacts = new WeakHashMap<>();

  static void enter(ServerPlayer player, BlockPos lower) {
    ServerLevel level = player.serverLevel();
    Contact contact = contacts.computeIfAbsent(player, ignored -> new Contact());
    int previous = contact.lastTouch;
    contact.lastTouch = player.tickCount;
    if (previous >= player.tickCount - 1 || player.tickCount < contact.cooldownUntil) return;

    // Movement packet validation finishes after entityInside and can undo an inline teleport.
    BlockPos sourcePos = lower.immutable();
    level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
      if (player.isRemoved() || player.serverLevel() != level) return;
      BlockState state = level.getBlockState(sourcePos);
      if (state.is(ModBlocks.VEILROOT_GATEWAY.get()) && !state.getValue(VeilrootGatewayBlock.UPPER)
          && state.getShape(level, sourcePos).bounds().move(sourcePos).expandTowards(0, 1, 0)
              .intersects(player.getBoundingBox())) {
        travel(player, level, sourcePos, contact);
      }
    }));
  }

  private static void travel(ServerPlayer player, ServerLevel level, BlockPos lower, Contact contact) {
    if (!(level.getBlockEntity(lower) instanceof GatewayOwner source) || !source.hasOwner()) return;
    UUID owner = source.owner();
    int affinity = source.getBlockState().getValue(VeilrootGatewayBlock.AFFINITY);
    GatewayRegistry index = GatewayRegistry.get(level);
    if (!valid(level, lower, owner, affinity)) {
      index.remove(lower);
      return;
    }

    BlockPos target = null;
    for (BlockPos candidate : index.members(owner, affinity)) {
      if (candidate.equals(lower)) continue;
      // Read only indexed positions. A normal chunk read acquires no permanent ticket.
      if (!valid(level, candidate, owner, affinity)) {
        index.removeIfMatching(candidate, owner, affinity);
        continue;
      }
      if (target != null) {
        fail(player, "unstable");
        return;
      }
      target = candidate;
    }
    if (target == null) {
      fail(player, "missing");
      return;
    }
    if (Math.hypot(target.getX() - lower.getX(), target.getZ() - lower.getZ()) > HexaliaConfig.gatewayMaxDistance()) {
      fail(player, "distance");
      return;
    }

    Direction facing = level.getBlockState(target).getValue(VeilrootGatewayBlock.FACING);
    BlockPos landing = target;
    if (!safe(level, player, landing)) landing = target.relative(facing);
    if (!safe(level, player, landing)) {
      fail(player, "unsafe");
      return;
    }
    Vec3 arrival = Vec3.atBottomCenterOf(landing);
    Vec3 departure = player.position();
    player.stopRiding();
    if (!player.teleportTo(level, arrival.x, arrival.y, arrival.z, Set.of(), facing.toYRot(), player.getXRot())) {
      fail(player, "unsafe");
      return;
    }
    contact.cooldownUntil = player.tickCount + 20;
    player.fallDistance = 0;
    player.setDeltaMovement(Vec3.ZERO);
    particles(level, departure);
    particles(level, arrival);
    level.playSound(null, landing, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.5F, 1F);
  }

  private static boolean valid(ServerLevel level, BlockPos pos, UUID owner, int affinity) {
    BlockState lower = level.getBlockState(pos);
    if (!lower.is(ModBlocks.VEILROOT_GATEWAY.get()) || lower.getValue(VeilrootGatewayBlock.UPPER)
        || lower.getValue(VeilrootGatewayBlock.AFFINITY) != affinity
        || !(level.getBlockEntity(pos) instanceof GatewayOwner record) || !record.isOwner(owner)) return false;
    BlockPos log = pos.relative(lower.getValue(VeilrootGatewayBlock.FACING).getOpposite());
    return level.getBlockState(pos.above()) == lower.setValue(VeilrootGatewayBlock.UPPER, true)
        && level.getBlockState(log).is(BlockTags.LOGS) && level.getBlockState(log.above()).is(BlockTags.LOGS);
  }

  private static boolean safe(ServerLevel level, ServerPlayer player, BlockPos feet) {
    BlockPos floor = feet.below();
    if (!level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) return false;
    for (BlockPos pos : new BlockPos[]{floor, feet, feet.above()}) {
      BlockState state = level.getBlockState(pos);
      if (!state.getFluidState().isEmpty() || player.getType().isBlockDangerous(state)
          || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.WITHER_ROSE)) return false;
    }
    var bounds = player.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(feet));
    return !level.isOutsideBuildHeight(feet.above()) && level.getWorldBorder().isWithinBounds(bounds)
        && level.noCollision(player, bounds);
  }

  private static void fail(ServerPlayer player, String reason) {
    player.displayClientMessage(Component.translatable("message.hexalia.gateway." + reason), true);
  }

  private static void particles(ServerLevel level, Vec3 position) {
    level.sendParticles(ModParticleTypes.VEILROOT_PORTAL.get(), position.x, position.y + 0.9,
        position.z, 32, 0.25, 0.55, 0.25, 0.4);
  }
}
