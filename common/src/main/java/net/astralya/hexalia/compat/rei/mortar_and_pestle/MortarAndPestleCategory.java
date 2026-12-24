package net.astralya.hexalia.compat.rei.mortar_and_pestle;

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

public final class MortarAndPestleCategory implements DisplayCategory<MortarAndPestleDisplay> {

  public static final CategoryIdentifier<MortarAndPestleDisplay> MORTAR_AND_PESTLE =
      CategoryIdentifier.of(HexaliaMod.MODID, "mortar_and_pestle");

  @Override
  public CategoryIdentifier<? extends MortarAndPestleDisplay> getCategoryIdentifier() {
    return MORTAR_AND_PESTLE;
  }

  @Override
  public Component getTitle() {
    return Component.translatable("block.hexalia.mortar_and_pestle");
  }

  @Override
  public Renderer getIcon() {
    return EntryStacks.of(ModBlocks.MORTAR_AND_PESTLE.get());
  }

  @Override
  public List<Widget> setupDisplay(MortarAndPestleDisplay display, Rectangle bounds) {
    List<Widget> widgets = new LinkedList<>();
    widgets.add(Widgets.createRecipeBase(bounds));
    Rectangle area = HexaliaREIClientPlugin.centeredInto(bounds, 112, 24);

    List<EntryIngredient> inputs = display.getInputEntries();
    for (int i = 0; i < Math.min(inputs.size(), 3); i++) {
      widgets.add(Widgets.createSlot(new Point(area.x + (3 + i * 19), area.y + (5)))
          .entries(inputs.get(i)).markInput());
    }
    widgets.add(Widgets.createArrow(new Point(area.x + 61, area.y + 4)));
    List<EntryIngredient> outputs = display.getOutputEntries();
    if (!outputs.isEmpty()) {
      widgets.add(Widgets.createSlot(new Point(area.x + 91, area.y + 5))
          .entries(outputs.get(0)).markOutput());
    }

    return widgets;
  }

  @Override
  public int getDisplayHeight() {
    return 32;
  }
}
