package dev.lumenmp.paper.listener;

import dev.lumenmp.paper.player.LumenPlayerHolder;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerListener implements Listener {

    private final LumenPlayerHolder playerHolder;

    public PlayerListener(final LumenPlayerHolder playerHolder) {
        this.playerHolder = playerHolder;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        event.joinMessage(Component.empty());
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        event.quitMessage(Component.empty());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void removeFromHolder(final PlayerQuitEvent event) {
        this.playerHolder.remove(event.getPlayer());
    }
}
