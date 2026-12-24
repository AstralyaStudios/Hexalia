package net.astralya.hexalia.particle;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.astralya.hexalia.HexaliaMod;
import net.astralya.hexalia.particle.custom.ColoredSporeParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

public class ModParticleType {

  public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
      DeferredRegister.create(HexaliaMod.MODID, Registries.PARTICLE_TYPE);

  public static final RegistrySupplier<SimpleParticleType> GALE_BURST =
      PARTICLE_TYPES.register("gale_burst", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> GALE_GUST =
      PARTICLE_TYPES.register("gale_gust", () -> new SimpleParticleType(false) {});

  public static final RegistrySupplier<ParticleType<ColoredSporeParticleOptions>> SPORE =
      PARTICLE_TYPES.register(
          "spore",
          () ->
              new ParticleType<ColoredSporeParticleOptions>(
                  false, ColoredSporeParticleOptions.DESERIALIZER) {
                @Override
                public com.mojang.serialization.Codec<ColoredSporeParticleOptions> codec() {
                  return ColoredSporeParticleOptions.CODEC;
                }
              });
  public static final RegistrySupplier<SimpleParticleType> FIREFLY =
      PARTICLE_TYPES.register("firefly", () -> new SimpleParticleType(true) {});

  public static final RegistrySupplier<SimpleParticleType> LEAVES =
      PARTICLE_TYPES.register("leaves", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> INFUSED_BUBBLES =
      PARTICLE_TYPES.register("infused_bubbles", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> VEILROOT_PORTAL =
      PARTICLE_TYPES.register("veilroot_portal", () -> new SimpleParticleType(false) {});

  public static final RegistrySupplier<SimpleParticleType> SPARKLE =
      PARTICLE_TYPES.register("sparkle", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> HEX_MOTES =
      PARTICLE_TYPES.register("hex_motes", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> RITUAL_GLYPH =
      PARTICLE_TYPES.register("ritual_glyph", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> CELESTIAL_GLYPH =
      PARTICLE_TYPES.register("celestial_glyph", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> SUMMONING_GLYPH =
      PARTICLE_TYPES.register("summoning_glyph", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> CACOFEY_DUST =
      PARTICLE_TYPES.register("cacofey_dust", () -> new SimpleParticleType(true) {});
  public static final RegistrySupplier<SimpleParticleType> CACOFEY_DUST_HELD =
      PARTICLE_TYPES.register("cacofey_dust_held", () -> new SimpleParticleType(true) {});

  public static void register() {
    PARTICLE_TYPES.register();
  }
}
