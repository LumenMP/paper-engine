package dev.lumenmp.paper.item;

import dev.lumenmp.paper.player.LumenPlayer;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public interface ItemService {

    void registerItem(final CustomItem item);

    void registerItems(final CustomItem... items);

    void unregisterItem(final String identifier);

    void unregisterItems(final String... identifiers);

    ItemStack buildItem(final CustomItem item, final LumenPlayer player);

    <I extends CustomItem> @Nullable I findItem(final String identifier);

    <I extends CustomItem> @Nullable I findItem(final Class<I> itemClass);

    <I extends CustomItem> @Nullable I findItem(final @Nullable ItemStack itemStack);
}
