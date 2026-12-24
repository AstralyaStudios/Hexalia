package net.astralya.hexalia.entity.custom.projectile;

import net.astralya.hexalia.entity.ModEntities;
import net.astralya.hexalia.item.ModItems;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class GaleSacProjectile extends ThrowableItemProjectile {

  public GaleSacProjectile(EntityType<? extends GaleSacProjectile> type, Level level) {
    super(type, level);
  }

  public GaleSacProjectile(Level level) {
    super(ModEntities.GALE_SAC.get(), level);
  }

  public GaleSacProjectile(Level level, LivingEntity owner) {
    super(ModEntities.GALE_SAC.get(), owner, level);
  }

  @Override
  protected Item getDefaultItem() {
    return ModItems.GALE_SAC.get();
  }

  @Override
  protected double getDefaultGravity() {
    return 0.05D;
  }

  @Override
  protected void onHit(HitResult hit) {
    super.onHit(hit);

    if (!(level() instanceof ServerLevel server)) return;

    Vec3 impact = hit.getLocation();
    double radius = 3.0;
    for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class,
        new AABB(impact, impact).inflate(radius),
        entity -> entity.isAlive() && entity.getBoundingBox().distanceToSqr(impact) <= radius * radius)) {
      Vec3 offset = target.getBoundingBox().getCenter().subtract(impact);
      Vec3 impulse = offset.lengthSqr() < 1.0E-8 ? new Vec3(0, 1, 0) : offset.normalize();
      target.hurt(damageSources().thrown(this, getOwner()), 4.0F);
      target.push(impulse.x * 1.5, impulse.y * 1.5, impulse.z * 1.5);
      target.hurtMarked = true;
    }

    if (getOwner() instanceof ServerPlayer player && player.mayBuild()) {
      for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(impact.subtract(radius, radius, radius)),
          BlockPos.containing(impact.add(radius, radius, radius)))) {
        if (pos.distToCenterSqr(impact) <= radius * radius && server.getBlockState(pos).is(Blocks.COBWEB)
            && server.mayInteract(player, pos) && canBreakWeb(server, pos.immutable(), player)
            && server.getBlockState(pos).is(Blocks.COBWEB)) {
          server.destroyBlock(pos, false, player);
        }
      }
    }
    server.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, impact.x, impact.y, impact.z, 1, 0, 0, 0, 0);
    server.playSound(null, impact.x, impact.y, impact.z, SoundEvents.WIND_CHARGE_BURST.value(),
        SoundSource.PLAYERS, 1.0F, 1.0F);
    discard();
  }

  @ExpectPlatform
  public static boolean canBreakWeb(ServerLevel level, BlockPos pos, ServerPlayer player) {
    throw new AssertionError();
  }
}
