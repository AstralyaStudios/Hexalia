package net.astralya.hexalia.compat.rei.ritual_table;

import java.util.LinkedList;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.compat.NaturesRitualViewer;
import net.astralya.hexalia.compat.RitualViewerLayout;
import net.astralya.hexalia.compat.rei.HexaliaREIClientPlugin;
import net.minecraft.network.chat.Component;

public final class RitualTableCategory implements DisplayCategory<RitualTableDisplay> {

  private final net.astralya.hexalia.recipe.RitualTableRecipe.RitualKind kind;

  public RitualTableCategory(net.astralya.hexalia.recipe.RitualTableRecipe.RitualKind kind) {
    this.kind = kind;
  }

  @Override
  public CategoryIdentifier<? extends RitualTableDisplay> getCategoryIdentifier() {
    return CategoryIdentifier.of(NaturesRitualViewer.categoryId(kind));
  }

  @Override
  public Component getTitle() {
    return NaturesRitualViewer.categoryTitle(kind);
  }

  @Override
  public Renderer getIcon() {
    return EntryStacks.of(ModBlocks.RITUAL_TABLE.get());
  }

  @Override
  public List<Widget> setupDisplay(RitualTableDisplay display, Rectangle bounds) {
    List<Widget> widgets = new LinkedList<>();
    widgets.add(Widgets.createRecipeBase(bounds));
    Rectangle startPoint = HexaliaREIClientPlugin.centeredInto(
        bounds, RitualViewerLayout.WIDTH, RitualViewerLayout.HEIGHT);
    widgets.add(Widgets.createArrow(new Point(startPoint.x + RitualViewerLayout.ARROW_X,
        startPoint.y + RitualViewerLayout.ARROW_Y)));

    List<EntryIngredient> ingredientEntries = display.getInputEntries();

    if (ingredientEntries != null) {
      for (int i = 0;
          i < Math.min(ingredientEntries.size(), RitualViewerLayout.INPUT_X.length);
          i++) {
        widgets.add(
            Widgets.createSlot(
                    new Point(
                        startPoint.x + RitualViewerLayout.INPUT_X[i],
                        startPoint.y + RitualViewerLayout.INPUT_Y[i]))
                .entries(ingredientEntries.get(i))
                .markInput());
      }
    }

    List<EntryIngredient> outputs = display.getOutputEntries();
    if (outputs != null && !outputs.isEmpty()) {
      widgets.add(
          Widgets.createSlot(
                  new Point(
                      startPoint.x + RitualViewerLayout.OUTPUT_X,
                      startPoint.y + RitualViewerLayout.OUTPUT_Y))
              .entries(outputs.get(0))
              .markOutput());
    }

    widgets.add(Widgets.createSlot(new Point(startPoint.x + RitualViewerLayout.ENERGY_ICON_X, startPoint.y + RitualViewerLayout.ENERGY_Y))
        .entries(display.energyEntries()).disableBackground());
    widgets.add(Widgets.createLabel(new Point(startPoint.x + RitualViewerLayout.ENERGY_TEXT_X, startPoint.y + RitualViewerLayout.ENERGY_LINE_ONE_Y + 4), display.energyFirstLine())
        .leftAligned().color(0x404040, 0xC0C0C0).noShadow());
    widgets.add(Widgets.createLabel(new Point(startPoint.x + RitualViewerLayout.ENERGY_TEXT_X, startPoint.y + RitualViewerLayout.ENERGY_LINE_TWO_Y + 4), display.energySecondLine())
        .leftAligned().color(0x404040, 0xC0C0C0).noShadow());
    widgets.add(Widgets.createTooltip(new Rectangle(startPoint.x + 4,
        startPoint.y + RitualViewerLayout.ENERGY_Y, RitualViewerLayout.WIDTH - 8, RitualViewerLayout.HEIGHT - RitualViewerLayout.ENERGY_Y), display.energyTooltip()));

    if (display.requiresSoul()) {
      widgets.add(
          Widgets.createTexturedWidget(
              NaturesRitualViewer.SOUL_ICON,
              startPoint.x + RitualViewerLayout.SOUL_X,
              startPoint.y + RitualViewerLayout.SOUL_Y,
              0,
              0,
              NaturesRitualViewer.SOUL_SIZE,
              NaturesRitualViewer.SOUL_SIZE));
      widgets.add(
          Widgets.createTooltip(
              new Rectangle(
                  startPoint.x + RitualViewerLayout.SOUL_X,
                  startPoint.y + RitualViewerLayout.SOUL_Y,
                  NaturesRitualViewer.SOUL_SIZE,
                  NaturesRitualViewer.SOUL_SIZE),
              Component.translatable(NaturesRitualViewer.SOUL_TOOLTIP)));
    }

    return widgets;
  }

  @Override
  public int getDisplayHeight() {
    return RitualViewerLayout.HEIGHT + 8;
  }
}
