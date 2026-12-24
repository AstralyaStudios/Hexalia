package net.astralya.hexalia.compat.rei.small_cauldron;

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
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.compat.rei.HexaliaREIClientPlugin;
import net.minecraft.network.chat.Component;

public final class SmallCauldronCategory implements DisplayCategory<SmallCauldronDisplay> {

  public static final CategoryIdentifier<SmallCauldronDisplay> SMALL_CAULDRON =
      CategoryIdentifier.of(HexaliaMod.MODID, "small_cauldron");

  @Override
  public CategoryIdentifier<? extends SmallCauldronDisplay> getCategoryIdentifier() {
    return SMALL_CAULDRON;
  }

  @Override
  public Component getTitle() {
    return Component.translatable("container.hexalia.small_cauldron");
  }

  @Override
  public Renderer getIcon() {
    return EntryStacks.of(ModBlocks.SMALL_CAULDRON.get());
  }

  @Override
  public List<Widget> setupDisplay(SmallCauldronDisplay display, Rectangle bounds) {
    List<Widget> widgets = new LinkedList<>();
    widgets.add(Widgets.createRecipeBase(bounds));
    Rectangle area = HexaliaREIClientPlugin.centeredInto(bounds, 92, 46);

    List<EntryIngredient> inputs = display.getInputEntries();
    for (int i = 0; i < Math.min(inputs.size(), 4); i++) {
      widgets.add(Widgets.createSlot(new Point(area.x + (3 + (i % 2) * 20), area.y + (3 + (i / 2) * 20)))
          .entries(inputs.get(i)).markInput());
    }
    widgets.add(Widgets.createArrow(new Point(area.x + 44, area.y + 14)));
    List<EntryIngredient> outputs = display.getOutputEntries();
    if (!outputs.isEmpty()) {
      widgets.add(Widgets.createSlot(new Point(area.x + 73, area.y + 15))
          .entries(outputs.get(0)).markOutput());
    }

    return widgets;
  }

  @Override
  public int getDisplayHeight() {
    return 54;
  }
}
