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
import net.astralya.hexalia.item.ModItems;
import net.astralya.hexalia.recipe.MutationRecipe;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MutationRecipeCategory implements IRecipeCategory<MutationRecipe> {

  public static final ResourceLocation UID = new ResourceLocation(HexaliaMod.MODID, "mutation");

  public static final RecipeType<MutationRecipe> MUTATION_RECIPE_RECIPE_TYPE =
      new RecipeType<>(UID, MutationRecipe.class);

  private final IGuiHelper graphics;
  private final IDrawable icon;

  private static final int WIDTH = 80;
  private static final int HEIGHT = 48;

  public MutationRecipeCategory(IGuiHelper helper) {
    this.graphics = helper;
    this.icon =
        helper.createDrawableIngredient(
            VanillaTypes.ITEM_STACK, new ItemStack(ModItems.MUTAVIS.get()));
  }

  @Override
  public RecipeType<MutationRecipe> getRecipeType() {
    return MUTATION_RECIPE_RECIPE_TYPE;
  }

  @Override
  public Component getTitle() {
    return Component.translatable("item.hexalia.mutavis");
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
      MutationRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      GuiGraphics guiGraphics,
      double mouseX,
      double mouseY) {
    graphics.getRecipeArrow().draw(guiGraphics, 28, 4);
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, MutationRecipe recipe, IFocusGroup focuses) {
    builder.addSlot(RecipeIngredientRole.INPUT, 3, 5)
        .setBackground(graphics.getSlotDrawable(), -1, -1)
        .addIngredients(recipe.getInput());
    builder.addSlot(RecipeIngredientRole.OUTPUT, 58, 5)
        .setBackground(graphics.getSlotDrawable(), -1, -1)
        .addItemStack(recipe.getResultItem(null));
    builder.addSlot(RecipeIngredientRole.CATALYST, 3, 27)
        .setBackground(graphics.getSlotDrawable(), -1, -1)
        .addItemStack(new ItemStack(ModItems.MUTAVIS.get()));
  }

  @Override
  public void getTooltip(
      ITooltipBuilder tooltip,
      MutationRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      double mouseX,
      double mouseY) {
    if (mouseX >= 2 && mouseX < 20 && mouseY >= 26 && mouseY < 44) {
      tooltip.add(Component.translatable("tooltip.hexalia.mutation"));
    }
  }
}
