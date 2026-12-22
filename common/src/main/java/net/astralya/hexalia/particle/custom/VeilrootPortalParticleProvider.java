package net.astralya.hexalia.particle.custom;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class VeilrootPortalParticleProvider implements ParticleProvider<SimpleParticleType> {
  private static final int[] PALETTE = {0x173326, 0x264A38, 0x48785A};
  private final PortalParticle.Provider portal;

  public VeilrootPortalParticleProvider(SpriteSet sprites) {
    portal = new PortalParticle.Provider(sprites);
  }

  @Override
  public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y,
      double z, double dx, double dy, double dz) {
    Particle particle = portal.createParticle(type, level, x, y, z, dx, dy, dz);
    int color = PALETTE[level.random.nextInt(PALETTE.length)];
    particle.setColor((color >> 16) / 255F, ((color >> 8) & 255) / 255F, (color & 255) / 255F);
    return particle;
  }
}
