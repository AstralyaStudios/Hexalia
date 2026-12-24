package net.astralya.hexalia.compat.emi.mortar_and_pestle;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.astralya.hexalia.recipe.MortarAndPestleRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

public final class MortarAndPestleEmiRecipe implements EmiRecipe {


  private final MortarAndPestleRecipe recipe;
  private final List<EmiIngredient> inputs;
  private final List<EmiStack> outputs;

  public MortarAndPestleEmiRecipe(MortarAndPestleRecipe recipe) {
    this.recipe = recipe;
    this.inputs = getInputs(recipe);
    this.outputs = List.of(EmiStack.of(recipe.getResultItem(null).copy()));
  }

  @Override
  public EmiRecipeCategory getCategory() {
    return MortarAndPestleEmiCategory.CATEGORY;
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
    return 112;
  }

  @Override
  public int getDisplayHeight() {
    return 24;
  }

  @Override
  public void addWidgets(WidgetHolder widgets) {
    for (int i = 0; i < Math.min(inputs.size(), 3); i++) {
      widgets.addSlot(inputs.get(i), 3 + i * 19 - 1, 5 - 1);
    }
    widgets.addTexture(EmiTexture.EMPTY_ARROW, 61, 4);
    widgets.addSlot(outputs.get(0), 90, 4).recipeContext(this);
  }

  private static List<EmiIngredient> getInputs(MortarAndPestleRecipe recipe) {
    List<EmiIngredient> list = new ArrayList<>();

    for (Ingredient ingredient : recipe.getIngredients()) {
      list.add(EmiIngredient.of(ingredient));
    }

    return list;
  }
}
