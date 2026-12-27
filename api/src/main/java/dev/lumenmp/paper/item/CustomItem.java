package dev.lumenmp.paper.item;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.common.identifier.Identifiable;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.player.LumenPlayer;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public abstract class CustomItem implements Identifiable<String>, Listener {

    protected final String id;
    protected final TranslationKey translationKey;

    protected CustomItem(final String id) {
        this.id = id;
        this.translationKey = TranslationKeys.ITEM_KEY.append(id);
    }

    @Override
    public String id() {
        return this.id;
    }

    public abstract ItemStack buildIcon(final LumenPlayer player);

    public void onBlockPlace(final LumenPlayer player, final BlockPlaceEvent event) {}

    public void onDrop(final LumenPlayer player, final PlayerDropItemEvent event) {}

    public void onHandSwap(final LumenPlayer player, final PlayerSwapHandItemsEvent event) {}

    public void onInteract(final LumenPlayer player, final PlayerInteractEvent event) {}

    public void onInventoryClick(final LumenPlayer player, final InventoryClickEvent event) {}
}
