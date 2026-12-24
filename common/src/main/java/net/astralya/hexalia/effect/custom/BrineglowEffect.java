package net.astralya.hexalia.effect.custom;

import net.astralya.hexalia.Hexalia;
import net.astralya.hexalia.effect.ModMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class BrineglowEffect extends MobEffect {
  private static final ResourceLocation MINING_SPEED_ID =
      ResourceLocation.fromNamespaceAndPath(Hexalia.MOD_ID, "brineglow_mining_speed");
  // Match vanilla Aqua Affinity: the default submerged mining multiplier is 0.2.
  private static final AttributeModifier MINING_SPEED =
      new AttributeModifier(MINING_SPEED_ID, 4.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

  public BrineglowEffect() {
    super(MobEffectCategory.BENEFICIAL, 0x49C5BD);
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
    return true;
  }

  @Override
  public boolean applyEffectTick(LivingEntity entity, int amplifier) {
    if (entity.level().isClientSide) return true;
    var speed = entity.getAttribute(Attributes.SUBMERGED_MINING_SPEED);
    if (speed == null) return true;

    var aquaAffinity =
        entity.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
            .getHolder(Enchantments.AQUA_AFFINITY);
    if (aquaAffinity.isPresent()
        && EnchantmentHelper.getEnchantmentLevel(aquaAffinity.get(), entity) > 0) {
      speed.removeModifier(MINING_SPEED_ID);
    } else if (!speed.hasModifier(MINING_SPEED_ID)) {
      speed.addTransientModifier(MINING_SPEED);
    }
    return true;
  }

  @Override
  public void removeAttributeModifiers(AttributeMap attributes) {
    super.removeAttributeModifiers(attributes);
    var speed = attributes.getInstance(Attributes.SUBMERGED_MINING_SPEED);
    if (speed != null) speed.removeModifier(MINING_SPEED_ID);
  }

  public static boolean activeUnderwater(LivingEntity entity) {
    return entity.isEyeInFluid(FluidTags.WATER)
        && entity.hasEffect(ModMobEffects.holder(ModMobEffects.BRINEGLOW));
  }
}
