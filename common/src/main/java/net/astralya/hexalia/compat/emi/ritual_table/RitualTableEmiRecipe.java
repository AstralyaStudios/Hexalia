package net.astralya.hexalia.compat.emi.ritual_table;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.astralya.hexalia.compat.NaturesRitualViewer;
import net.astralya.hexalia.compat.RitualViewerLayout;
import net.astralya.hexalia.recipe.RitualTableRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class RitualTableEmiRecipe implements EmiRecipe {

  private final RitualTableRecipe recipe;
  private final List<EmiIngredient> inputs;
  private final List<EmiStack> outputs;

  public RitualTableEmiRecipe(RitualTableRecipe recipe) {
    this.recipe = recipe;
    this.inputs = getInputs(recipe);
    this.outputs = List.of(EmiStack.of(NaturesRitualViewer.result(recipe)));
  }

  @Override
  public EmiRecipeCategory getCategory() {
    return switch (recipe.ritualKind()) {
      case NATURE -> RitualTableEmiCategory.NATURE;
      case CELESTIAL -> RitualTableEmiCategory.CELESTIAL;
      case SUMMONING -> RitualTableEmiCategory.SUMMONING;
    };
  }

  @Override
  public ResourceLocation getId() {
    return this.recipe.getId();
  }

  @Override
  public List<EmiIngredient> getInputs() {
    return this.inputs;
  }

  @Override
  public List<EmiStack> getOutputs() {
    return this.outputs;
  }

  @Override
  public int getDisplayWidth() {
    return RitualViewerLayout.WIDTH;
  }

  @Override
  public int getDisplayHeight() {
    return RitualViewerLayout.HEIGHT;
  }

  @Override
  public void addWidgets(WidgetHolder widgets) {
    widgets.addTexture(EmiTexture.EMPTY_ARROW, RitualViewerLayout.ARROW_X, RitualViewerLayout.ARROW_Y);
    for (int i = 0; i < inputs.size(); i++) {
      widgets.addSlot(inputs.get(i), RitualViewerLayout.INPUT_X[i] - 1,
          RitualViewerLayout.INPUT_Y[i] - 1);
    }
    if (recipe.requiresSoul()) {
      widgets.addTexture(
          NaturesRitualViewer.SOUL_ICON,
          RitualViewerLayout.SOUL_X,
          RitualViewerLayout.SOUL_Y,
          NaturesRitualViewer.SOUL_SIZE,
          NaturesRitualViewer.SOUL_SIZE,
          0,
          0,
          NaturesRitualViewer.SOUL_SIZE,
          NaturesRitualViewer.SOUL_SIZE,
          NaturesRitualViewer.SOUL_SIZE,
          NaturesRitualViewer.SOUL_SIZE);
      widgets.addTooltipText(
          List.of(Component.translatable(NaturesRitualViewer.SOUL_TOOLTIP)),
          RitualViewerLayout.SOUL_X,
          RitualViewerLayout.SOUL_Y,
          NaturesRitualViewer.SOUL_SIZE,
          NaturesRitualViewer.SOUL_SIZE);
    }

    widgets.addSlot(EmiIngredient.of(NaturesRitualViewer.energyIcons(recipe).stream()
            .map(EmiStack::of).toList()), RitualViewerLayout.ENERGY_ICON_X - 1, RitualViewerLayout.ENERGY_Y - 1).drawBack(false);
    widgets.addText(NaturesRitualViewer.energyFirstLine(recipe), RitualViewerLayout.ENERGY_TEXT_X, RitualViewerLayout.ENERGY_LINE_ONE_Y, 0x404040, false);
    widgets.addText(NaturesRitualViewer.energySecondLine(recipe), RitualViewerLayout.ENERGY_TEXT_X, RitualViewerLayout.ENERGY_LINE_TWO_Y, 0x404040, false);
    widgets.addTooltipText(NaturesRitualViewer.energyTooltip(recipe),
        4, RitualViewerLayout.ENERGY_Y, RitualViewerLayout.WIDTH - 8, RitualViewerLayout.HEIGHT - RitualViewerLayout.ENERGY_Y);

    widgets
        .addSlot(this.outputs.get(0), RitualViewerLayout.OUTPUT_X - 1, RitualViewerLayout.OUTPUT_Y - 1)
        .recipeContext(this);
  }

  private static List<EmiIngredient> getInputs(RitualTableRecipe recipe) {
    List<EmiIngredient> list = new ArrayList<>();

    for (int i = 0;
        i < Math.min(recipe.getIngredients().size(), RitualViewerLayout.INPUT_X.length);
        i++) {
      list.add(EmiIngredient.of(recipe.getIngredients().get(i)));
    }

    return list;
  }
}
