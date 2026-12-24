package net.astralya.hexalia.sound;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.astralya.hexalia.HexaliaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ModSoundEvents {
  public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
      DeferredRegister.create(HexaliaMod.MODID, Registries.SOUND_EVENT);

  public static final RegistrySupplier<SoundEvent> MANDRAKE_SCREAM =
      registerSoundEvent("mandrake_scream");
  public static final RegistrySupplier<SoundEvent> RITUAL_SUCCESS =
      registerSoundEvent("ritual_success");
  public static final RegistrySupplier<SoundEvent> RITUAL_WHISPERS =
      registerSoundEvent("ritual_whispers");
  public static final RegistrySupplier<SoundEvent> RITUAL_START = registerSoundEvent("ritual_start");
  public static final RegistrySupplier<SoundEvent> RITUAL_PROCESS = registerSoundEvent("ritual_process");
  public static final RegistrySupplier<SoundEvent> ABSORBING_SOULS = registerSoundEvent("absorbing_souls");
  public static final RegistrySupplier<SoundEvent> FIREFLY_BUSH = registerSoundEvent("firefly_bush");
  public static final RegistrySupplier<SoundEvent> RITUAL_END = registerSoundEvent("ritual_end");
  public static final RegistrySupplier<SoundEvent> SAC_IMPACT = registerSoundEvent("sac_impact");
  public static final RegistrySupplier<SoundEvent> WIND_BURST = registerSoundEvent("wind_burst");
  public static final RegistrySupplier<SoundEvent> CACOFEY_GIGGLE =
      registerSoundEvent("cacofey_giggle");
  public static final RegistrySupplier<SoundEvent> CACOFEY_IDLE =
      registerSoundEvent("cacofey_idle");

  public static final RegistrySupplier<SoundEvent> GALE_BURST = registerSoundEvent("gale_burst");

  private static RegistrySupplier<SoundEvent> registerSoundEvent(String name) {
    ResourceLocation id = new ResourceLocation(HexaliaMod.MODID, name);
    return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
  }

  public static void register() {
    SOUND_EVENTS.register();
  }
}
