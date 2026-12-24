package net.astralya.hexalia.compat.jei.util;

import java.util.List;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import net.astralya.hexalia.compat.HexaliaRecipeGuiLayout;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class JeiLayoutHelper {
  private final IDrawable background;

  public JeiLayoutHelper(IGuiHelper graphics) {
    this.background = graphics.getSlotDrawable();
  }

  public IRecipeSlotBuilder addNamedInput(
      IRecipeLayoutBuilder builder, Ingredient ingredient, int x, int y, String name) {
    return addInput(builder, ingredient, x, y).setSlotName(name);
  }

  public IRecipeSlotBuilder addInput(
      IRecipeLayoutBuilder builder, Ingredient ingredient, int x, int y) {
    return builder.addInputSlot(x + 1, y + 1).setBackground(background, -1, -1).addIngredients(ingredient);
  }

  public IRecipeSlotBuilder addOutput(
      IRecipeLayoutBuilder builder, ItemStack output, int x, int y) {
    return builder.addOutputSlot(x + 1, y + 1).setBackground(background, -1, -1).addItemStack(output.copy());
  }

  public void addIngredientSlots(
      IRecipeLayoutBuilder builder, List<Ingredient> ingredients, HexaliaRecipeGuiLayout layout) {
    for (int index = 0; index < Math.min(ingredients.size(), layout.inputCount()); index++) {
      addInput(builder, ingredients.get(index), layout.inputX(index), layout.inputY(index));
    }
  }

  public IRecipeSlotBuilder addOutput(
      IRecipeLayoutBuilder builder, ItemStack output, HexaliaRecipeGuiLayout layout) {
    return addOutput(builder, output, layout.outputX(), layout.outputY());
  }
}
