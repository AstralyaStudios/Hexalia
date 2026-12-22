package net.astralya.hexalia.recipe;

import net.astralya.hexalia.component.ModComponents;
import net.astralya.hexalia.component.item.IdolBinding;
import net.astralya.hexalia.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class WarpingIdolRecipe extends CustomRecipe {
  public WarpingIdolRecipe(CraftingBookCategory category) {
    super(category);
  }

  private static @Nullable IdolBinding binding(CraftingInput input) {
    if (input.ingredientCount() != 2) return null;
    IdolBinding binding = null;
    boolean sap = false;
    for (int i = 0; i < input.size(); i++) {
      ItemStack stack = input.getItem(i);
      if (stack.is(ModItems.SILK_IDOL.get())) binding = stack.get(ModComponents.IDOL_BINDING.get());
      if (stack.is(ModItems.BOTTLE_OF_WARP_SAP.get())) sap = true;
    }
    return sap ? binding : null;
  }

  @Override
  public boolean matches(CraftingInput input, Level level) {
    return binding(input) != null;
  }

  @Override
  public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
    IdolBinding binding = binding(input);
    if (binding == null) return ItemStack.EMPTY;
    ItemStack result = new ItemStack(ModItems.WARPING_IDOL.get());
    result.set(ModComponents.IDOL_BINDING.get(), binding);
    return result;
  }

  @Override
  public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
    NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
    for (int i = 0; i < input.size(); i++) {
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
    return ModRecipeTypes.WARPING_IDOL_SERIALIZER.get();
  }
}
