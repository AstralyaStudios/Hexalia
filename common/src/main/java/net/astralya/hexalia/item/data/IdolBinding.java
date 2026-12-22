package net.astralya.hexalia.item.data;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record IdolBinding(UUID uuid, String name) {
  private static final String TAG_KEY = "IdolBinding";

  public static @Nullable IdolBinding load(ItemStack stack) {
    CompoundTag tag = stack.getTagElement(TAG_KEY);
    if (tag == null || !tag.hasUUID("Uuid") || tag.getString("Name").isEmpty()) return null;
    return new IdolBinding(tag.getUUID("Uuid"), tag.getString("Name"));
  }

  public void save(ItemStack stack) {
    CompoundTag tag = stack.getOrCreateTagElement(TAG_KEY);
    tag.putUUID("Uuid", uuid);
    tag.putString("Name", name);
  }
}
