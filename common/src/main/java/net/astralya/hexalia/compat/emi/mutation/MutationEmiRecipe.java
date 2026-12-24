package net.astralya.hexalia.compat.emi.mutation;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.astralya.hexalia.item.ModItems;
import net.astralya.hexalia.recipe.MutationRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class MutationEmiRecipe implements EmiRecipe {


  private final MutationRecipe recipe;
  private final List<EmiIngredient> inputs;
  private final List<EmiStack> outputs;

  public MutationEmiRecipe(MutationRecipe recipe) {
    this.recipe = recipe;
    this.inputs = List.of(EmiIngredient.of(recipe.getInput()));
    this.outputs = List.of(EmiStack.of(recipe.getResultItem(null).copy()));
  }

  @Override
  public EmiRecipeCategory getCategory() {
    return MutationEmiCategory.CATEGORY;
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
    return 80;
  }

  @Override
  public int getDisplayHeight() {
    return 48;
  }

  @Override
  public void addWidgets(WidgetHolder widgets) {
    widgets.addSlot(inputs.get(0), 2, 4);
    widgets.addTexture(EmiTexture.EMPTY_ARROW, 28, 4);
    widgets.addSlot(outputs.get(0), 57, 4).recipeContext(this);
    widgets.addSlot(EmiStack.of(ModItems.MUTAVIS.get()), 2, 26);
    widgets.addTooltipText(
        List.of(Component.translatable("tooltip.hexalia.mutation")), 2, 26, 18, 18);
  }
}
