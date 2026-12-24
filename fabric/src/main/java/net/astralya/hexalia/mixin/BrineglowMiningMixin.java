package net.astralya.hexalia.mixin;

import net.astralya.hexalia.effect.custom.BrineglowEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
abstract class BrineglowMiningMixin {
  @Redirect(
      method = "getDestroySpeed",
      at = @At(value = "INVOKE",
          target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;hasAquaAffinity(Lnet/minecraft/world/entity/LivingEntity;)Z"))
  private boolean hexalia$allowSubmergedMining(LivingEntity player) {
    return EnchantmentHelper.hasAquaAffinity(player) || BrineglowEffect.activeUnderwater(player);
  }
}
