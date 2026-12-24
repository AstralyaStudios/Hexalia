package net.astralya.hexalia.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.astralya.hexalia.compat.HexaliaRecipeGuiLayout;
import net.astralya.hexalia.compat.NaturesRitualViewerIndicator;
import net.astralya.hexalia.compat.RitualEnergyViewerIndicator;
import net.astralya.hexalia.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class HexaliaEmiRecipe implements EmiRecipe {
  private final EmiRecipeCategory category;
  private final HexaliaRecipeGuiLayout layout;
  private final ResourceLocation id;
  private final List<EmiIngredient> inputs;
  private final List<EmiStack> outputs;
  private final List<Component> recipeTooltips;
  private final List<Component> outputTooltips;
  private final boolean drawRitualBrazierFocus;
  private final boolean showRitualTableFocusTooltip;
  private final boolean showMutationTooltip;
  private final boolean showSoulIndicator;
  private final RitualEnergyViewerIndicator energy;

  public HexaliaEmiRecipe(
      EmiRecipeCategory category,
      HexaliaRecipeGuiLayout layout,
      ResourceLocation id,
      List<EmiIngredient> inputs,
      EmiStack output) {
    this(category, layout, id, inputs, output, List.of(), List.of());
  }

  public HexaliaEmiRecipe(
      EmiRecipeCategory category,
      HexaliaRecipeGuiLayout layout,
      ResourceLocation id,
      List<EmiIngredient> inputs,
      EmiStack output,
      List<Component> recipeTooltips,
      List<Component> outputTooltips) {
    this(
        category,
        layout,
        id,
        inputs,
        output,
        recipeTooltips,
        outputTooltips,
        false,
        false,
        false,
        false);
  }

  public HexaliaEmiRecipe(
      EmiRecipeCategory category,
      HexaliaRecipeGuiLayout layout,
      ResourceLocation id,
      List<EmiIngredient> inputs,
      EmiStack output,
      List<Component> recipeTooltips,
      List<Component> outputTooltips,
      boolean drawRitualBrazierFocus,
      boolean showRitualTableFocusTooltip,
      boolean showMutationTooltip,
      boolean showSoulIndicator) {
    this(
        category,
        layout,
        id,
        inputs,
        output,
        recipeTooltips,
        outputTooltips,
        drawRitualBrazierFocus,
        showRitualTableFocusTooltip,
        showMutationTooltip,
        showSoulIndicator,
        null);
  }

  public HexaliaEmiRecipe(
      EmiRecipeCategory category,
      HexaliaRecipeGuiLayout layout,
      ResourceLocation id,
      List<EmiIngredient> inputs,
      EmiStack output,
      List<Component> recipeTooltips,
      List<Component> outputTooltips,
      boolean drawRitualBrazierFocus,
      boolean showRitualTableFocusTooltip,
      boolean showMutationTooltip,
      boolean showSoulIndicator,
      RitualEnergyViewerIndicator energy) {
    this.category = category;
    this.layout = layout;
    this.id = id;
    this.inputs = List.copyOf(inputs);
    this.outputs = List.of(output);
    this.recipeTooltips = List.copyOf(recipeTooltips);
    this.outputTooltips = List.copyOf(outputTooltips);
    this.drawRitualBrazierFocus = drawRitualBrazierFocus;
    this.showRitualTableFocusTooltip = showRitualTableFocusTooltip;
    this.showMutationTooltip = showMutationTooltip;
    this.showSoulIndicator = showSoulIndicator;
    this.energy = energy;
  }

  @Override
  public EmiRecipeCategory getCategory() {
    return category;
  }

  @Override
  public @Nullable ResourceLocation getId() {
    return id;
  }

  @Override
  public List<EmiIngredient> getInputs() {
    return inputs;
  }

  @Override
  public List<EmiStack> getOutputs() {
    return outputs;
  }

  @Override
  public int getDisplayWidth() {
    return layout.width();
  }

  @Override
  public int getDisplayHeight() {
    return layout.height();
  }

  @Override
  public void addWidgets(WidgetHolder widgets) {
    widgets.addTexture(EmiTexture.EMPTY_ARROW, layout.arrowX(), layout.arrowY());

    if (energy != null) {
      widgets
          .addSlot(
              EmiIngredient.of(
                  net.minecraft.world.item.crafting.Ingredient.of(energy.icons().stream())),
              HexaliaRecipeGuiLayout.ENERGY_ICON_X,
              HexaliaRecipeGuiLayout.ENERGY_Y - 1)
          .drawBack(false);
      widgets.addText(energy.firstLine(), HexaliaRecipeGuiLayout.ENERGY_TEXT_X, HexaliaRecipeGuiLayout.ENERGY_FIRST_LINE_Y, 0x404040, false);
      widgets.addText(energy.secondLine(), HexaliaRecipeGuiLayout.ENERGY_TEXT_X, HexaliaRecipeGuiLayout.ENERGY_SECOND_LINE_Y, 0x404040, false);
      widgets.addTooltipText(
          energy.tooltip(),
          0,
          HexaliaRecipeGuiLayout.ENERGY_Y,
          layout.width(),
          layout.height() - HexaliaRecipeGuiLayout.ENERGY_Y);
    }

    if (showSoulIndicator) {
      widgets.addTexture(
          NaturesRitualViewerIndicator.TEXTURE,
          NaturesRitualViewerIndicator.X,
          NaturesRitualViewerIndicator.Y,
          NaturesRitualViewerIndicator.WIDTH,
          NaturesRitualViewerIndicator.HEIGHT,
          0,
          0,
          NaturesRitualViewerIndicator.WIDTH,
          NaturesRitualViewerIndicator.HEIGHT,
          NaturesRitualViewerIndicator.WIDTH,
          NaturesRitualViewerIndicator.HEIGHT);
      widgets.addTooltipText(
          List.of(Component.translatable(NaturesRitualViewerIndicator.TOOLTIP_KEY)),
          NaturesRitualViewerIndicator.X,
          NaturesRitualViewerIndicator.Y,
          NaturesRitualViewerIndicator.WIDTH,
          NaturesRitualViewerIndicator.HEIGHT);
    }

    if (!recipeTooltips.isEmpty()) {
      widgets.addTooltipText(recipeTooltips, 0, 0, layout.width(), layout.height());
    }

    if (drawRitualBrazierFocus || showRitualTableFocusTooltip) {
      widgets.addSlot(EmiStack.of(ModItems.HEX_FOCUS.get()),
          HexaliaRecipeGuiLayout.FOCUS_HINT_X, HexaliaRecipeGuiLayout.FOCUS_HINT_Y);
      widgets.addTooltipText(List.of(Component.translatable("tooltip.hexalia.hex_focus_gui")),
          HexaliaRecipeGuiLayout.FOCUS_HINT_X, HexaliaRecipeGuiLayout.FOCUS_HINT_Y, 18, 18);
    }
    if (showMutationTooltip) {
      widgets.addSlot(EmiStack.of(ModItems.MUTAVIS.get()),
          HexaliaRecipeGuiLayout.MUTATION_HINT_X, HexaliaRecipeGuiLayout.MUTATION_HINT_Y);
      widgets.addTooltipText(List.of(Component.translatable("tooltip.hexalia.mutation")),
          HexaliaRecipeGuiLayout.MUTATION_HINT_X, HexaliaRecipeGuiLayout.MUTATION_HINT_Y, 18, 18);
    }

    for (int index = 0; index < Math.min(inputs.size(), layout.inputCount()); index++) {
      widgets
          .addSlot(inputs.get(index), layout.inputX(index), layout.inputY(index));
    }

    if (!outputs.isEmpty()) {
      var outputSlot =
          widgets
              .addSlot(outputs.get(0), layout.outputX(), layout.outputY())
              .recipeContext(this);
      for (Component tooltip : outputTooltips) {
        outputSlot.appendTooltip(tooltip);
      }
    }
  }
}
