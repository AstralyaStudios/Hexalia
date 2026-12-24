package net.astralya.hexalia.compat.rei.mutation;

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
import net.astralya.hexalia.HexaliaMod;
import net.astralya.hexalia.compat.rei.HexaliaREIClientPlugin;
import net.astralya.hexalia.item.ModItems;
import net.minecraft.network.chat.Component;

public final class MutationCategory implements DisplayCategory<MutationDisplay> {

  public static final CategoryIdentifier<MutationDisplay> MUTATION =
      CategoryIdentifier.of(HexaliaMod.MODID, "mutation");

  @Override
  public CategoryIdentifier<? extends MutationDisplay> getCategoryIdentifier() {
    return MUTATION;
  }

  @Override
  public Component getTitle() {
    return Component.translatable("item.hexalia.mutavis");
  }

  @Override
  public Renderer getIcon() {
    return EntryStacks.of(ModItems.MUTAVIS.get());
  }

  @Override
  public List<Widget> setupDisplay(MutationDisplay display, Rectangle bounds) {
    List<Widget> widgets = new LinkedList<>();
    widgets.add(Widgets.createRecipeBase(bounds));
    Rectangle area = HexaliaREIClientPlugin.centeredInto(bounds, 80, 48);

    List<EntryIngredient> inputs = display.getInputEntries();
    if (!inputs.isEmpty()) {
      widgets.add(Widgets.createSlot(new Point(area.x + 3, area.y + 5))
          .entries(inputs.get(0)).markInput());
    }
    widgets.add(Widgets.createArrow(new Point(area.x + 28, area.y + 4)));
    List<EntryIngredient> outputs = display.getOutputEntries();
    if (!outputs.isEmpty()) {
      widgets.add(Widgets.createSlot(new Point(area.x + 58, area.y + 5))
          .entries(outputs.get(0)).markOutput());
    }

    widgets.add(Widgets.createSlot(new Point(area.x + 3, area.y + 27))
        .entry(EntryStacks.of(ModItems.MUTAVIS.get())));
    widgets.add(Widgets.createTooltip(new Rectangle(area.x + 2, area.y + 26, 18, 18),
        Component.translatable("tooltip.hexalia.mutation")));

    return widgets;
  }

  @Override
  public int getDisplayHeight() {
    return 56;
  }
}
