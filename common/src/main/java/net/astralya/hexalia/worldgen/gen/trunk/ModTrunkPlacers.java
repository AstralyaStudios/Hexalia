package net.astralya.hexalia.worldgen.gen.trunk;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.astralya.hexalia.HexaliaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public final class ModTrunkPlacers {
  public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS =
      DeferredRegister.create(HexaliaMod.MODID, Registries.TRUNK_PLACER_TYPE);

  public static final RegistrySupplier<TrunkPlacerType<CottonwoodTrunkPlacer>> COTTONWOOD =
      TRUNK_PLACERS.register("cottonwood", () -> new TrunkPlacerType<>(CottonwoodTrunkPlacer.CODEC));

  public static final RegistrySupplier<TrunkPlacerType<WillowTrunkPlacer>> WILLOW =
      TRUNK_PLACERS.register("willow", () -> new TrunkPlacerType<>(WillowTrunkPlacer.CODEC));

  private ModTrunkPlacers() {}

  public static void register() {
    TRUNK_PLACERS.register();
  }
}
