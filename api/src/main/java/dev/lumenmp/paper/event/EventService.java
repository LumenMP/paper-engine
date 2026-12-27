package dev.lumenmp.paper.event;

import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public final class EventService {

    private final Plugin plugin;

    public EventService(final Plugin plugin) {
        this.plugin = plugin;
    }

    public void registerListener(final Listener listener) {
        this.plugin.getServer().getPluginManager().registerEvents(listener, this.plugin);
    }

    public void registerListeners(final Listener... listeners) {
        for (final Listener listener : listeners) {
            this.registerListener(listener);
        }
    }

    public <E extends Event> E dispatchEvent(final E event) {
        event.callEvent();
        return event;
    }
}
