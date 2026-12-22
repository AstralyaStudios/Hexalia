package net.astralya.hexalia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.astralya.hexalia.gameplay.enchantedplant.WaylockField;
import net.minecraft.world.phys.Vec3;
import net.astralya.hexalia.effect.ModMobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Unique
    private final LivingEntity hexalia$livingEntity = (LivingEntity) (Object) this;

    @WrapMethod(method = "randomTeleport")
    private boolean hexalia$redirectRandomTeleport(
            double x, double y, double z, boolean particles, Operation<Boolean> original) {
        return WaylockField.randomTeleport(
                hexalia$livingEntity,
                new Vec3(x, y, z),
                target -> original.call(target.x, target.y, target.z, particles));
    }

    @Inject(
            at = @At("HEAD"),
            method = "hurt"
    )
    public void damageMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.getEntity() instanceof Player player && player.hasEffect(ModMobEffects.BLOODLUST.get())) {
            float healthStealAmount = Math.min(6, amount / 4);
            if (healthStealAmount >= 1) {
                player.playSound(SoundEvents.NETHER_WART_BREAK, 1.0F, 1.0F);
                player.heal(healthStealAmount);
            }

        }
    }

    @Inject(at = @At("TAIL"), method = "getDamageAfterArmorAbsorb")
    public void returnDamage(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)) return;
        float newAmount = cir.getReturnValue();
        Entity attacker = source.getEntity();
        if (hexalia$livingEntity.hasEffect(ModMobEffects.SPIKESKIN.get())
                && attacker instanceof LivingEntity livingAttacker && livingAttacker != hexalia$livingEntity
                && !hexalia$livingEntity.level().isClientSide()) {
            livingAttacker.hurt(livingAttacker.damageSources().indirectMagic(livingAttacker, hexalia$livingEntity),
                    (float) (newAmount * 0.2)
                            + Objects.requireNonNull(hexalia$livingEntity.getEffect(ModMobEffects.SPIKESKIN.get())).getAmplifier() + 1);
        }
    }
}
