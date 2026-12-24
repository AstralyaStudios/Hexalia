package net.astralya.hexalia.compat.jei.category;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.astralya.hexalia.compat.HexaliaRecipeGuiLayout;
import net.astralya.hexalia.compat.NaturesRitualViewerIndicator;
import net.astralya.hexalia.compat.RitualEnergyViewerIndicator;
import net.astralya.hexalia.item.ModItems;
import net.astralya.hexalia.recipe.NaturesRitualRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

public final class NaturesRitualJeiCategory
    extends AbstractHexaliaJeiCategory<NaturesRitualRecipe> {
  private final IDrawableStatic soulIndicator;

  public NaturesRitualJeiCategory(
      IGuiHelper guiHelper, RecipeType<NaturesRitualRecipe> recipeType, String titleKey) {
    super(
        guiHelper,
        recipeType,
        titleKey,
        ModItems.RITUAL_TABLE.get(),
        HexaliaRecipeGuiLayout.NATURES_RITUAL);
    soulIndicator =
        guiHelper.createDrawable(
            NaturesRitualViewerIndicator.TEXTURE,
            0,
            0,
            NaturesRitualViewerIndicator.WIDTH,
            NaturesRitualViewerIndicator.HEIGHT);
  }

  @Override
  public void setRecipe(
      IRecipeLayoutBuilder builder, NaturesRitualRecipe recipe, IFocusGroup focuses) {
    HexaliaRecipeGuiLayout layout = HexaliaRecipeGuiLayout.NATURES_RITUAL;
    slots.addNamedInput(
        builder, recipe.centerIngredient(), layout.inputX(0), layout.inputY(0), "ritual_table");

    for (int index = 0; index < Math.min(recipe.offerings().size(), 8); index++) {
      slots.addNamedInput(
          builder,
          recipe.offerings().get(index),
          layout.inputX(index + 1),
          layout.inputY(index + 1),
          "ritual_brazier_" + (index + 1));
    }
    var energy = RitualEnergyViewerIndicator.of(recipe);
    builder
        .addSlot(RecipeIngredientRole.RENDER_ONLY, HexaliaRecipeGuiLayout.ENERGY_ICON_X + 1, HexaliaRecipeGuiLayout.ENERGY_Y)
        .addItemStacks(energy.icons());
    slots.addOutput(builder, displayResult(recipe), layout);
  }

  @Override
  public void getTooltip(
      ITooltipBuilder tooltipBuilder,
      NaturesRitualRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      double mouseX,
      double mouseY) {
    if (mouseY >= HexaliaRecipeGuiLayout.ENERGY_Y)
      tooltipBuilder.addAll(RitualEnergyViewerIndicator.of(recipe).tooltip());
  }

  private static ItemStack displayResult(NaturesRitualRecipe recipe) {
    if (recipe.isItemResult()) return recipe.itemResult();
    EntityType<?> type =
        recipe
            .entityResult()
            .flatMap(result -> BuiltInRegistries.ENTITY_TYPE.getOptional(result.entity()))
            .orElse(null);
    SpawnEggItem spawnEgg = type == null ? null : SpawnEggItem.byId(type);
    return spawnEgg == null ? ItemStack.EMPTY : spawnEgg.getDefaultInstance();
  }

  @Override
  public void draw(
      NaturesRitualRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      GuiGraphics guiGraphics,
      double mouseX,
      double mouseY) {
    super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
    drawEnergyLabel(guiGraphics, recipe);
  }

  @Override
  public void createRecipeExtras(
      IRecipeExtrasBuilder builder, NaturesRitualRecipe recipe, IFocusGroup focuses) {
    if (recipe.requiresSoul()) {
      builder.addDrawable(
          soulIndicator, NaturesRitualViewerIndicator.X, NaturesRitualViewerIndicator.Y);
      builder.addWidget(new SoulIndicatorTooltip());
    }
  }

  private static void drawEnergyLabel(GuiGraphics guiGraphics, NaturesRitualRecipe recipe) {
    var font = net.minecraft.client.Minecraft.getInstance().font;
    var energy = RitualEnergyViewerIndicator.of(recipe);
    guiGraphics.drawString(font, energy.firstLine(), HexaliaRecipeGuiLayout.ENERGY_TEXT_X,
        HexaliaRecipeGuiLayout.ENERGY_FIRST_LINE_Y, 0x404040, false);
    guiGraphics.drawString(font, energy.secondLine(), HexaliaRecipeGuiLayout.ENERGY_TEXT_X,
        HexaliaRecipeGuiLayout.ENERGY_SECOND_LINE_Y, 0x404040, false);
  }

  private static final class SoulIndicatorTooltip implements IRecipeWidget {
    @Override
    public ScreenPosition getPosition() {
      return new ScreenPosition(NaturesRitualViewerIndicator.X, NaturesRitualViewerIndicator.Y);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
      if (mouseX >= 0
          && mouseX < NaturesRitualViewerIndicator.WIDTH
          && mouseY >= 0
          && mouseY < NaturesRitualViewerIndicator.HEIGHT) {
        tooltip.add(Component.translatable(NaturesRitualViewerIndicator.TOOLTIP_KEY));
      }
    }
  }
}
