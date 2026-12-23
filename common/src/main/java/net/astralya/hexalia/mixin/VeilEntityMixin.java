package net.astralya.hexalia.mixin;

import java.util.ArrayList;
import java.util.List;
import net.astralya.hexalia.effect.FadingVeil;
import net.astralya.hexalia.util.ModTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class VeilEntityMixin {
  @Shadow
  private static Vec3 collideWithShapes(Vec3 motion, AABB box, List<VoxelShape> shapes) {
    throw new AssertionError();
  }

  @Inject(method = "collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true)
  private void hexalia$phase(Vec3 motion, CallbackInfoReturnable<Vec3> cir) {
    Entity entity = (Entity) (Object) this;
    if ((motion.x == 0 && motion.z == 0) || !FadingVeil.active(entity)) return;

    var level = entity.level();
    var box = entity.getBoundingBox();
    var entities = level.getEntityCollisions(entity, box.expandTowards(motion));
    double y = motion.y == 0 ? 0 : Entity.collideBoundingBox(entity,
        new Vec3(0, motion.y, 0), box, level, entities).y;
    var horizontal = new Vec3(motion.x, 0, motion.z);
    var raised = box.move(0, y, 0);
    var obstacles = new ArrayList<>(entities);
    var border = level.getWorldBorder();
    var swept = raised.expandTowards(horizontal);
    if (border.isInsideCloseToBorder(entity, swept)) {
      obstacles.add(border.getCollisionShape());
    }
    new BlockCollisions<>(level, entity, swept, false,
        (pos, shape) -> level.getBlockState(pos).is(ModTags.Blocks.PHASE_IMMUNE)
            ? shape : Shapes.empty()).forEachRemaining(shape -> {
              if (!shape.isEmpty()) obstacles.add(shape);
            });
    cir.setReturnValue(collideWithShapes(horizontal, raised, obstacles).add(0, y, 0));
  }

  @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
  private void hexalia$ignoreSuffocation(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
    if (source.is(DamageTypes.IN_WALL) && FadingVeil.active((Entity) (Object) this)) {
      cir.setReturnValue(true);
    }
  }
}
