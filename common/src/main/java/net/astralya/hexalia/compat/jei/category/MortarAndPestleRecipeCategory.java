package net.astralya.hexalia.compat.jei.category;

import javax.annotation.ParametersAreNonnullByDefault;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.astralya.hexalia.HexaliaMod;
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.recipe.MortarAndPestleRecipe;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MortarAndPestleRecipeCategory implements IRecipeCategory<MortarAndPestleRecipe> {

  public static final ResourceLocation UID =
      new ResourceLocation(HexaliaMod.MODID, "mortar_and_pestle");

  public static final RecipeType<MortarAndPestleRecipe> MORTAR_AND_PESTLE_RECIPE_TYPE =
      new RecipeType<>(UID, MortarAndPestleRecipe.class);

  private static final int WIDTH = 112;
  private static final int HEIGHT = 24;

  private final IGuiHelper graphics;
  private final IDrawable icon;

  public MortarAndPestleRecipeCategory(IGuiHelper helper) {
    this.graphics = helper;
    this.icon =
        helper.createDrawableIngredient(
            VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.MORTAR_AND_PESTLE.get()));
  }

  @Override
  public RecipeType<MortarAndPestleRecipe> getRecipeType() {
    return MORTAR_AND_PESTLE_RECIPE_TYPE;
  }

  @Override
  public Component getTitle() {
    return Component.translatable("block.hexalia.mortar_and_pestle");
  }

  @Override
  public @Nullable IDrawable getIcon() {
    return icon;
  }

  @Override
  public int getWidth() {
    return WIDTH;
  }

  @Override
  public int getHeight() {
    return HEIGHT;
  }

  @Override
  public void draw(
      MortarAndPestleRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      GuiGraphics guiGraphics,
      double mouseX,
      double mouseY) {
    graphics.getRecipeArrow().draw(guiGraphics, 61, 4);
  }

  @Override
  public void setRecipe(
      IRecipeLayoutBuilder builder, MortarAndPestleRecipe recipe, IFocusGroup focuses) {
    var ingredients = recipe.getIngredients();
    for (int i = 0; i < Math.min(ingredients.size(), 3); i++) {
      builder.addSlot(RecipeIngredientRole.INPUT, 3 + i * 19, 5)
          .setBackground(graphics.getSlotDrawable(), -1, -1)
          .addIngredients(ingredients.get(i));
    }
    builder.addSlot(RecipeIngredientRole.OUTPUT, 91, 5)
        .setBackground(graphics.getSlotDrawable(), -1, -1)
        .addItemStack(recipe.getResultItem(null));
  }
}
