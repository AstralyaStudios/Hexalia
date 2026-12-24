package net.astralya.hexalia.compat.emi.small_cauldron;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.astralya.hexalia.recipe.SmallCauldronRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

public final class SmallCauldronEmiRecipe implements EmiRecipe {


  private final SmallCauldronRecipe recipe;
  private final List<EmiIngredient> inputs;
  private final List<EmiStack> outputs;

  public SmallCauldronEmiRecipe(SmallCauldronRecipe recipe) {
    this.recipe = recipe;
    this.inputs = getInputs(recipe);
    this.outputs = List.of(EmiStack.of(recipe.getResultItem(null).copy()));
  }

  @Override
  public EmiRecipeCategory getCategory() {
    return SmallCauldronEmiCategory.CATEGORY;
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
    return 92;
  }

  @Override
  public int getDisplayHeight() {
    return 46;
  }

  @Override
  public void addWidgets(WidgetHolder widgets) {
    for (int i = 0; i < Math.min(inputs.size(), 4); i++) {
      widgets.addSlot(inputs.get(i), 3 + (i % 2) * 20 - 1, 3 + (i / 2) * 20 - 1);
    }
    widgets.addTexture(EmiTexture.EMPTY_ARROW, 44, 14);
    widgets.addSlot(outputs.get(0), 72, 14).recipeContext(this);
  }

  private static List<EmiIngredient> getInputs(SmallCauldronRecipe recipe) {
    List<EmiIngredient> list = new ArrayList<>();

    for (Ingredient ingredient : recipe.getIngredients()) {
      list.add(EmiIngredient.of(ingredient));
    }

    return list;
  }
}
