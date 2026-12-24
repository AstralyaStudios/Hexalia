package net.astralya.hexalia.compat.jei.category;

import java.util.List;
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
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.compat.NaturesRitualViewer;
import net.astralya.hexalia.compat.RitualViewerLayout;
import net.astralya.hexalia.recipe.RitualTableRecipe;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class RitualTableRecipeCategory implements IRecipeCategory<RitualTableRecipe> {

  private final RitualTableRecipe.RitualKind kind;
  private final RecipeType<RitualTableRecipe> recipeType;
  private final IGuiHelper graphics;
  private final IDrawable icon;
  private final IDrawable soulIcon;

  private static final int WIDTH = RitualViewerLayout.WIDTH;
  private static final int HEIGHT = RitualViewerLayout.HEIGHT;

  public RitualTableRecipeCategory(IGuiHelper helper, RitualTableRecipe.RitualKind kind) {
    this.kind = kind;
    this.recipeType = new RecipeType<>(NaturesRitualViewer.categoryId(kind), RitualTableRecipe.class);
    this.graphics = helper;
    this.icon =
        helper.createDrawableIngredient(
            VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.RITUAL_TABLE.get()));
    this.soulIcon =
        helper.createDrawable(
            NaturesRitualViewer.SOUL_ICON,
            0,
            0,
            NaturesRitualViewer.SOUL_SIZE,
            NaturesRitualViewer.SOUL_SIZE);
  }

  @Override
  public RecipeType<RitualTableRecipe> getRecipeType() {
    return recipeType;
  }

  @Override
  public Component getTitle() {
    return NaturesRitualViewer.categoryTitle(kind);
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
      RitualTableRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      GuiGraphics guiGraphics,
      double mouseX,
      double mouseY) {
    graphics.getRecipeArrow().draw(guiGraphics, RitualViewerLayout.ARROW_X, RitualViewerLayout.ARROW_Y);
    guiGraphics.drawString(net.minecraft.client.Minecraft.getInstance().font,
        NaturesRitualViewer.energyFirstLine(recipe), RitualViewerLayout.ENERGY_TEXT_X, RitualViewerLayout.ENERGY_LINE_ONE_Y, 0x404040, false);
    guiGraphics.drawString(net.minecraft.client.Minecraft.getInstance().font,
        NaturesRitualViewer.energySecondLine(recipe), RitualViewerLayout.ENERGY_TEXT_X, RitualViewerLayout.ENERGY_LINE_TWO_Y, 0x404040, false);
    if (recipe.requiresSoul())
      soulIcon.draw(guiGraphics, RitualViewerLayout.SOUL_X, RitualViewerLayout.SOUL_Y);
  }

  @Override
  public void setRecipe(
      IRecipeLayoutBuilder builder, RitualTableRecipe recipe, IFocusGroup focuses) {
    List<Ingredient> ingredients = recipe.getIngredients();

    for (int i = 0; i < Math.min(ingredients.size(), RitualViewerLayout.INPUT_X.length); i++) {
      builder.addSlot(RecipeIngredientRole.INPUT, RitualViewerLayout.INPUT_X[i],
              RitualViewerLayout.INPUT_Y[i])
          .setBackground(graphics.getSlotDrawable(), -1, -1)
          .addIngredients(ingredients.get(i));
    }

    builder.addSlot(RecipeIngredientRole.RENDER_ONLY, RitualViewerLayout.ENERGY_ICON_X, RitualViewerLayout.ENERGY_Y)
        .addItemStacks(NaturesRitualViewer.energyIcons(recipe));

    builder
        .addSlot(
            RecipeIngredientRole.OUTPUT, RitualViewerLayout.OUTPUT_X, RitualViewerLayout.OUTPUT_Y)
        .setBackground(graphics.getSlotDrawable(), -1, -1)
        .addItemStack(NaturesRitualViewer.result(recipe));
  }

  @Override
  public void getTooltip(
      ITooltipBuilder tooltip,
      RitualTableRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      double mouseX,
      double mouseY) {
    if (mouseY >= RitualViewerLayout.ENERGY_Y)
      NaturesRitualViewer.energyTooltip(recipe).forEach(tooltip::add);
    if (recipe.requiresSoul()
        && mouseX >= RitualViewerLayout.SOUL_X
        && mouseX < RitualViewerLayout.SOUL_X + NaturesRitualViewer.SOUL_SIZE
        && mouseY >= RitualViewerLayout.SOUL_Y
        && mouseY < RitualViewerLayout.SOUL_Y + NaturesRitualViewer.SOUL_SIZE) {
      tooltip.add(Component.translatable(NaturesRitualViewer.SOUL_TOOLTIP));
    }
  }
}
