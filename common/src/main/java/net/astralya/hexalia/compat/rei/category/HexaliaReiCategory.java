package net.astralya.hexalia.compat.rei.category;

import java.util.ArrayList;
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
import net.astralya.hexalia.compat.HexaliaRecipeGuiLayout;
import net.astralya.hexalia.compat.NaturesRitualViewerIndicator;
import net.astralya.hexalia.compat.RitualEnergyViewerIndicator;
import net.astralya.hexalia.compat.rei.HexaliaReiDisplay;
import net.astralya.hexalia.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;

public final class HexaliaReiCategory implements DisplayCategory<HexaliaReiDisplay> {
  private final CategoryIdentifier<HexaliaReiDisplay> category;
  private final Component title;
  private final Renderer icon;
  private final HexaliaRecipeGuiLayout layout;

  public HexaliaReiCategory(
      CategoryIdentifier<HexaliaReiDisplay> category,
      String titleKey,
      ItemLike iconItem,
      HexaliaRecipeGuiLayout layout) {
    this.category = category;
    this.title = Component.translatable(titleKey);
    this.icon = EntryStacks.of(iconItem);
    this.layout = layout;
  }

  @Override
  public CategoryIdentifier<? extends HexaliaReiDisplay> getCategoryIdentifier() {
    return category;
  }

  @Override
  public Component getTitle() {
    return title;
  }

  @Override
  public Renderer getIcon() {
    return icon;
  }

  @Override
  public int getDisplayWidth(HexaliaReiDisplay display) {
    return layout.width() + 8;
  }

  @Override
  public int getDisplayHeight() {
    return layout.height() + 8;
  }

  @Override
  public int getMaximumDisplaysPerPage() {
    return 1;
  }

  @Override
  public List<Widget> setupDisplay(HexaliaReiDisplay display, Rectangle bounds) {
    List<Widget> widgets = new ArrayList<>();
    widgets.add(Widgets.createRecipeBase(bounds));
    Rectangle area = new Rectangle(bounds.x + (bounds.width - layout.width()) / 2,
        bounds.y + (bounds.height - layout.height()) / 2, layout.width(), layout.height());
    widgets.add(Widgets.createArrow(point(area, layout.arrowX(), layout.arrowY())));
    addInputs(widgets, display, area, layout);
    addOutput(widgets, display, area, layout);

    if (layout == HexaliaRecipeGuiLayout.NATURES_RITUAL) {
      addRitualRequirements(widgets, display, area);
    } else if (layout == HexaliaRecipeGuiLayout.MUTATION) {
      widgets.add(Widgets.createSlot(point(area, HexaliaRecipeGuiLayout.MUTATION_HINT_X + 1,
          HexaliaRecipeGuiLayout.MUTATION_HINT_Y + 1)).entry(EntryStacks.of(ModItems.MUTAVIS.get())));
      widgets.add(Widgets.createTooltip(new Rectangle(area.x + HexaliaRecipeGuiLayout.MUTATION_HINT_X,
          area.y + HexaliaRecipeGuiLayout.MUTATION_HINT_Y, 18, 18),
          Component.translatable("tooltip.hexalia.mutation")));
    }

    if (!display.getRecipeTooltips().isEmpty()) {
      widgets.add(Widgets.createTooltip(area, display.getRecipeTooltips()));
    }
    return widgets;
  }

  private static void addRitualRequirements(
      List<Widget> widgets, HexaliaReiDisplay display, Rectangle bounds) {
    if (display.energy() != null) {
      RitualEnergyViewerIndicator energy = display.energy();
      widgets.add(
          Widgets.createSlot(point(bounds, HexaliaRecipeGuiLayout.ENERGY_ICON_X + 1, HexaliaRecipeGuiLayout.ENERGY_Y))
              .entries(EntryIngredient.of(energy.icons().stream().map(EntryStacks::of).toList()))
              .disableBackground());
      widgets.add(
          Widgets.createLabel(
              point(bounds, HexaliaRecipeGuiLayout.ENERGY_TEXT_X, HexaliaRecipeGuiLayout.ENERGY_FIRST_LINE_Y + 4), energy.firstLine())
              .leftAligned().color(0x404040, 0xC0C0C0).noShadow());
      widgets.add(
          Widgets.createLabel(
              point(bounds, HexaliaRecipeGuiLayout.ENERGY_TEXT_X, HexaliaRecipeGuiLayout.ENERGY_SECOND_LINE_Y + 4), energy.secondLine())
              .leftAligned().color(0x404040, 0xC0C0C0).noShadow());
      widgets.add(
          Widgets.createTooltip(
              new Rectangle(
                  bounds.x,
                  bounds.y + HexaliaRecipeGuiLayout.ENERGY_Y,
                  bounds.width,
                  bounds.height - HexaliaRecipeGuiLayout.ENERGY_Y),
              energy.tooltip()));
    }
    if (display.showSoulIndicator()) {
      widgets.add(
          Widgets.createTexturedWidget(
              NaturesRitualViewerIndicator.TEXTURE,
              new Rectangle(
                  bounds.x + NaturesRitualViewerIndicator.X,
                  bounds.y + NaturesRitualViewerIndicator.Y,
                  NaturesRitualViewerIndicator.WIDTH,
                  NaturesRitualViewerIndicator.HEIGHT),
              0,
              0,
              NaturesRitualViewerIndicator.WIDTH,
              NaturesRitualViewerIndicator.HEIGHT,
              NaturesRitualViewerIndicator.WIDTH,
              NaturesRitualViewerIndicator.HEIGHT));
      widgets.add(
          Widgets.createTooltip(
              new Rectangle(
                  bounds.x + NaturesRitualViewerIndicator.X,
                  bounds.y + NaturesRitualViewerIndicator.Y,
                  NaturesRitualViewerIndicator.WIDTH,
                  NaturesRitualViewerIndicator.HEIGHT),
              List.of(Component.translatable(NaturesRitualViewerIndicator.TOOLTIP_KEY))));
    }
  }

  private static void addInputs(
      List<Widget> widgets,
      HexaliaReiDisplay display,
      Rectangle bounds,
      HexaliaRecipeGuiLayout layout) {
    List<EntryIngredient> inputs = display.getInputEntries();
    for (int index = 0; index < Math.min(inputs.size(), layout.inputCount()); index++) {
      addInput(widgets, inputs.get(index), bounds, layout.inputX(index), layout.inputY(index));
    }
  }

  private static void addInput(
      List<Widget> widgets, EntryIngredient input, Rectangle bounds, int x, int y) {
    widgets.add(
        Widgets.createSlot(point(bounds, x + 1, y + 1))
            .entries(input)
            .markInput());
  }

  private static void addOutput(
      List<Widget> widgets,
      HexaliaReiDisplay display,
      Rectangle bounds,
      HexaliaRecipeGuiLayout layout) {
    if (display.getOutputEntries().isEmpty()) {
      return;
    }

    widgets.add(
        Widgets.createSlot(point(bounds, layout.outputX() + 1, layout.outputY() + 1))
            .entries(display.getOutputEntries().get(0))
            .markOutput());
  }

  private static Point point(Rectangle bounds, int x, int y) {
    return new Point(bounds.x + x, bounds.y + y);
  }
}
