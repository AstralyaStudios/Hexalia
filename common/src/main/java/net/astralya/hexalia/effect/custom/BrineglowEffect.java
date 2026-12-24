package net.astralya.hexalia.effect.custom;

import net.astralya.hexalia.effect.ModMobEffects;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class BrineglowEffect extends MobEffect {
  public BrineglowEffect() {
    super(MobEffectCategory.BENEFICIAL, 0x49C5BD);
  }

  public static boolean activeUnderwater(LivingEntity entity) {
    return entity.isEyeInFluid(FluidTags.WATER) && entity.hasEffect(ModMobEffects.BRINEGLOW.get());
  }
}
