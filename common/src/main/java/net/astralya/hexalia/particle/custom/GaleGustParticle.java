package net.astralya.hexalia.particle.custom;

import net.astralya.hexalia.particle.ModParticleType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public final class GaleGustParticle extends TextureSheetParticle {
  private final SpriteSet sprites;

  private GaleGustParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
    super(level, x, y, z);
    this.sprites = sprites;
    lifetime = 12 + random.nextInt(4);
    quadSize = 1.0F;
    setSize(1.0F, 1.0F);
    setSpriteFromAge(sprites);
  }

  @Override
  public void tick() {
    if (++age >= lifetime) {
      remove();
    } else {
      setSpriteFromAge(sprites);
    }
  }

  @Override
  public ParticleRenderType getRenderType() {
    return ParticleRenderType.PARTICLE_SHEET_LIT;
  }

  @Override
  public int getLightColor(float partialTick) {
    return 0xF000F0;
  }

  public static ParticleProvider<SimpleParticleType> gust(SpriteSet sprites) {
    return (type, level, x, y, z, dx, dy, dz) -> new GaleGustParticle(level, x, y, z, sprites);
  }

  public static ParticleProvider<SimpleParticleType> burst() {
    return (type, level, x, y, z, dx, dy, dz) -> new NoRenderParticle(level, x, y, z) {
      @Override
      public void tick() {
        // The small vanilla emitter produces three gusts on its first tick.
        for (int i = 0; i < 3; i++) {
          level.addParticle(ModParticleType.GALE_GUST.get(),
              x + random.nextDouble() - random.nextDouble(),
              y + random.nextDouble() - random.nextDouble(),
              z + random.nextDouble() - random.nextDouble(), 0, 0, 0);
        }
        remove();
      }
    };
  }
}
