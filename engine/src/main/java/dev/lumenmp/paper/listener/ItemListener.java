package dev.lumenmp.paper.listener;

import dev.lumenmp.paper.item.CustomItem;
import dev.lumenmp.paper.item.ItemService;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

public final class ItemListener implements Listener {

    private final ItemService itemService;
    private final LumenPlayerHolder playerHolder;

    public ItemListener(final ItemService itemService, final LumenPlayerHolder playerHolder) {
        this.itemService = itemService;
        this.playerHolder = playerHolder;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(final BlockPlaceEvent event) {
        this.dispatch(event.getPlayer(), (item, player) -> item.onBlockPlace(player, event), event.getItemInHand());
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(final PlayerDropItemEvent event) {
        this.dispatch(
                event.getPlayer(),
                (item, player) -> item.onDrop(player, event),
                event.getItemDrop().getItemStack());
    }

    @EventHandler(ignoreCancelled = true)
    public void onHandSwap(final PlayerSwapHandItemsEvent event) {
        this.dispatch(
                event.getPlayer(),
                (item, player) -> item.onHandSwap(player, event),
                event.getMainHandItem(),
                event.getOffHandItem());
    }

    @EventHandler
    public void onInteract(final PlayerInteractEvent event) {
        this.dispatch(event.getPlayer(), (item, player) -> item.onInteract(player, event), event.getItem());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(final InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof final Player player) {
            this.dispatch(
                    player,
                    (item, lumenPlayer) -> item.onInventoryClick(lumenPlayer, event),
                    event.getCurrentItem(),
                    event.getCursor(),
                    this.findKeyboardSwappedItem(player, event));
        }
    }

    private @Nullable ItemStack findKeyboardSwappedItem(final Player player, final InventoryClickEvent event) {
        if (event.getClick() == ClickType.SWAP_OFFHAND) {
            return player.getInventory().getItemInOffHand();
        }
        return event.getClick() == ClickType.NUMBER_KEY
                ? player.getInventory().getItem(event.getHotbarButton())
                : null;
    }

    private void dispatch(
            final Player player,
            final BiConsumer<CustomItem, LumenPlayer> action,
            final @Nullable ItemStack... itemStacks) {
        Stream.of(itemStacks)
                .<CustomItem>map(this.itemService::findItem)
                .filter(Objects::nonNull)
                .distinct()
                .forEach(item -> action.accept(item, this.playerHolder.player(player)));
    }
}
