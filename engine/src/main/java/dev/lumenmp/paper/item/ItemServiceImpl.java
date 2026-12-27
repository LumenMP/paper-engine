package dev.lumenmp.paper.item;

import dev.lumenmp.common.repository.Repository;
import dev.lumenmp.paper.event.EventService;
import dev.lumenmp.paper.player.LumenPlayer;
import org.bukkit.NamespacedKey;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ItemServiceImpl implements ItemService {

    private final Map<String, CustomItem> items = new LinkedHashMap<>();
    private final Repository<String, CustomItem> repository = new Repository<>(this.items);
    private final EventService eventService;
    private final NamespacedKey identifierKey;

    public ItemServiceImpl(final Plugin plugin, final EventService eventService) {
        this.eventService = eventService;
        this.identifierKey = new NamespacedKey(plugin, "custom_item");
    }

    @Override
    public void registerItem(final CustomItem item) {
        this.unregisterItem(item.id());
        this.repository.insert(item);
        this.eventService.registerListener(item);
    }

    @Override
    public void registerItems(final CustomItem... items) {
        for (final CustomItem item : items) {
            this.registerItem(item);
        }
    }

    @Override
    public void unregisterItem(final String identifier) {
        final CustomItem item = this.repository.find(identifier);
        if (item != null) {
            HandlerList.unregisterAll(item);
            this.repository.remove(identifier);
        }
    }

    @Override
    public void unregisterItems(final String... identifiers) {
        for (final String identifier : identifiers) {
            this.unregisterItem(identifier);
        }
    }

    @Override
    public ItemStack buildItem(final CustomItem item, final LumenPlayer player) {
        final ItemStack itemStack = item.buildIcon(player).clone();
        itemStack.editPersistentDataContainer(
                container -> container.set(this.identifierKey, PersistentDataType.STRING, item.id()));
        return itemStack;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends CustomItem> @Nullable I findItem(final String identifier) {
        return (I) this.repository.find(identifier);
    }

    @Override
    public <I extends CustomItem> @Nullable I findItem(final Class<I> itemClass) {
        return this.items.values().stream()
                .filter(itemClass::isInstance)
                .map(itemClass::cast)
                .findFirst()
                .orElse(null);
    }

    @Override
    public <I extends CustomItem> @Nullable I findItem(final @Nullable ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return null;
        }
        final String identifier =
                itemStack.getPersistentDataContainer().get(this.identifierKey, PersistentDataType.STRING);
        return identifier == null ? null : this.findItem(identifier);
    }
}
