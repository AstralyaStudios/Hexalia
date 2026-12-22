package net.astralya.hexalia.worldgen.gen.foliage;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.astralya.hexalia.HexaliaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public final class ModFoliagePlacers {
  private static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS =
      DeferredRegister.create(HexaliaMod.MODID, Registries.FOLIAGE_PLACER_TYPE);

  public static final RegistrySupplier<FoliagePlacerType<WillowFoliagePlacer>> WILLOW =
      FOLIAGE_PLACERS.register("willow", () -> new FoliagePlacerType<>(WillowFoliagePlacer.CODEC));

  private ModFoliagePlacers() {}

  public static void register() {
    FOLIAGE_PLACERS.register();
  }
}
