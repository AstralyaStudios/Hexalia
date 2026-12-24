package net.astralya.hexalia.fabric.integration;

import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketsApi;
import net.astralya.hexalia.item.ModItems;
import net.astralya.hexalia.integration.accessories.AccessoriesIntegration;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class TrinketsIntegration {
    private TrinketsIntegration() {}

    public static void register() {
        Trinket trinket = new Trinket() {};
        TrinketsApi.registerTrinket(ModItems.EARPLUGS.get(), trinket);
        TrinketsApi.registerTrinket(ModItems.WITCHHEART_CLUSTER.get(), trinket);
        TrinketsApi.registerTrinket(ModItems.WYRD_FEATHER.get(), trinket);
        TrinketsApi.registerTrinket(ModItems.SEAFOAM_TALISMAN.get(), trinket);
        TrinketsApi.registerTrinket(ModItems.SAGE_PENDANT.get(), trinket);
        TrinketsApi.registerTrinket(ModItems.MOONWARD_RING.get(), trinket);
        TrinketsApi.registerTrinket(ModItems.GREEN_OMEN.get(), trinket);
        AccessoriesIntegration.initialize(
                (player, item) -> !getEquippedStack(player, item).isEmpty(),
                TrinketsIntegration::getEquippedStack);
    }

    private static ItemStack getEquippedStack(Player player, Item item) {
        return TrinketsApi.getTrinketComponent(player)
                .flatMap(component -> component.getEquipped(item).stream()
                        .map(pair -> pair.getB())
                        .findFirst())
                .orElse(ItemStack.EMPTY);
    }
}
