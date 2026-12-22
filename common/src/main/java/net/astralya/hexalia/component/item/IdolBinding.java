package net.astralya.hexalia.component.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record IdolBinding(UUID uuid, String name) {
  public static final Codec<IdolBinding> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      UUIDUtil.CODEC.fieldOf("Uuid").forGetter(IdolBinding::uuid),
                      Codec.STRING.fieldOf("Name").forGetter(IdolBinding::name))
                  .apply(instance, IdolBinding::new));

  public static final StreamCodec<RegistryFriendlyByteBuf, IdolBinding> STREAM_CODEC =
      StreamCodec.composite(
          UUIDUtil.STREAM_CODEC,
          IdolBinding::uuid,
          ByteBufCodecs.STRING_UTF8,
          IdolBinding::name,
          IdolBinding::new);
}
