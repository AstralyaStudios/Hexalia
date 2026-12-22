package net.astralya.hexalia.recipe;

import net.astralya.hexalia.item.ModItems;
import net.astralya.hexalia.item.data.IdolBinding;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class WarpingIdolRecipe extends CustomRecipe {
  public WarpingIdolRecipe(ResourceLocation id, CraftingBookCategory category) {
    super(id, category);
  }

  private static @Nullable IdolBinding binding(CraftingContainer input) {
    IdolBinding binding = null;
    boolean sap = false;
    for (int i = 0; i < input.getContainerSize(); i++) {
      ItemStack stack = input.getItem(i);
      if (stack.isEmpty()) continue;
      if (stack.is(ModItems.SILK_IDOL.get()) && binding == null) {
        binding = IdolBinding.load(stack);
        if (binding == null) return null;
      } else if (stack.is(ModItems.BOTTLE_OF_WARP_SAP.get()) && !sap) {
        sap = true;
      } else {
        return null;
      }
    }
    return sap ? binding : null;
  }

  @Override
  public boolean matches(CraftingContainer input, Level level) {
    return binding(input) != null;
  }

  @Override
  public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
    IdolBinding binding = binding(input);
    if (binding == null) return ItemStack.EMPTY;
    ItemStack result = new ItemStack(ModItems.WARPING_IDOL.get());
    binding.save(result);
    return result;
  }

  @Override
  public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
    NonNullList<ItemStack> remaining = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
    for (int i = 0; i < input.getContainerSize(); i++) {
      if (input.getItem(i).is(ModItems.BOTTLE_OF_WARP_SAP.get())) {
        remaining.set(i, new ItemStack(Items.GLASS_BOTTLE));
      }
    }
    return remaining;
  }

  @Override
  public boolean canCraftInDimensions(int width, int height) {
    return width * height >= 2;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.WARPING_IDOL_SERIALIZER.get();
  }
}
