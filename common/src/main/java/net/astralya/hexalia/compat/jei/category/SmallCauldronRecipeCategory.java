package net.astralya.hexalia.compat.jei.category;

import javax.annotation.ParametersAreNonnullByDefault;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.astralya.hexalia.HexaliaMod;
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.recipe.SmallCauldronRecipe;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SmallCauldronRecipeCategory implements IRecipeCategory<SmallCauldronRecipe> {

  public static final ResourceLocation UID =
      new ResourceLocation(HexaliaMod.MODID, "small_cauldron");

  public static final RecipeType<SmallCauldronRecipe> SMALL_CAULDRON_RECIPE_TYPE =
      new RecipeType<>(UID, SmallCauldronRecipe.class);

  private static final int WIDTH = 92;
  private static final int HEIGHT = 46;

  private final IGuiHelper graphics;
  private final IDrawable icon;

  public SmallCauldronRecipeCategory(IGuiHelper helper) {
    this.graphics = helper;
    this.icon =
        helper.createDrawableIngredient(
            VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.SMALL_CAULDRON.get()));
  }

  @Override
  public RecipeType<SmallCauldronRecipe> getRecipeType() {
    return SMALL_CAULDRON_RECIPE_TYPE;
  }

  @Override
  public Component getTitle() {
    return Component.translatable("container.hexalia.small_cauldron");
  }

  @Override
  public @Nullable IDrawable getIcon() {
    return this.icon;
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
      SmallCauldronRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      GuiGraphics guiGraphics,
      double mouseX,
      double mouseY) {
    graphics.getRecipeArrow().draw(guiGraphics, 44, 14);
  }

  @Override
  public void setRecipe(
      IRecipeLayoutBuilder builder, SmallCauldronRecipe recipe, IFocusGroup focuses) {
    var ingredients = recipe.getIngredients();
    for (int i = 0; i < Math.min(ingredients.size(), 4); i++) {
      builder.addSlot(RecipeIngredientRole.INPUT, 3 + (i % 2) * 20, 3 + (i / 2) * 20)
          .setBackground(graphics.getSlotDrawable(), -1, -1)
          .addIngredients(ingredients.get(i));
    }
    builder.addSlot(RecipeIngredientRole.OUTPUT, 73, 15)
        .setBackground(graphics.getSlotDrawable(), -1, -1)
        .addItemStack(recipe.getResultItem(null));
  }

  @Override
  public void getTooltip(
      ITooltipBuilder tooltip,
      SmallCauldronRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      double mouseX,
      double mouseY) {}
}
