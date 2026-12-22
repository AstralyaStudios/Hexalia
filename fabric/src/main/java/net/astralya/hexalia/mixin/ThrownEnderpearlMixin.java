package net.astralya.hexalia.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.astralya.hexalia.gameplay.enchantedplant.WaylockField;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {
    @WrapOperation(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;teleportTo(DDD)V"))
    private void hexalia$redirectPearl(Entity owner, double x, double y, double z, Operation<Void> original) {
        WaylockField.intercept(owner, owner.position(), new Vec3(x, y, z), target -> {
            original.call(owner, target.x, target.y, target.z);
            return true;
        });
    }

    @WrapOperation(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;dismountTo(DDD)V"))
    private void hexalia$redirectPassenger(ServerPlayer owner, double x, double y, double z, Operation<Void> original) {
        WaylockField.intercept(owner, owner.position(), new Vec3(x, y, z), target -> {
            original.call(owner, target.x, target.y, target.z);
            return true;
        });
    }
}
