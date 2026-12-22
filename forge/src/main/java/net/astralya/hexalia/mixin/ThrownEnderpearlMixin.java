package net.astralya.hexalia.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.astralya.hexalia.gameplay.enchantedplant.WaylockField;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {
    // Forge moves the player once before applying the event destination.
    @Inject(method = "onHit", at = @At("HEAD"))
    private void hexalia$rememberOrigin(HitResult hit, CallbackInfo ci, @Share("origin") LocalRef<Vec3> origin) {
        Entity owner = ((ThrownEnderpearl) (Object) this).getOwner();
        if (owner != null) origin.set(owner.position());
    }

    @WrapOperation(method = "onHit",
            slice = @Slice(from = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraftforge/event/entity/EntityTeleportEvent$EnderPearl;getTargetX()D")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;teleportTo(DDD)V"))
    private void hexalia$redirectPearl(Entity owner, double x, double y, double z,
            Operation<Void> original, @Share("origin") LocalRef<Vec3> origin) {
        WaylockField.intercept(owner, origin.get(), new Vec3(x, y, z), target -> {
            original.call(owner, target.x, target.y, target.z);
            return true;
        });
    }
}
