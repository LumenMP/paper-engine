package dev.lumenmp.paper.listener;

import dev.lumenmp.paper.player.LumenPlayerHolder;
import dev.lumenmp.paper.server.ServerHeartbeat;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerListener implements Listener {

    private final LumenPlayerHolder playerHolder;
    private final ServerHeartbeat heartbeat;

    public PlayerListener(final LumenPlayerHolder playerHolder, final ServerHeartbeat heartbeat) {
        this.playerHolder = playerHolder;
        this.heartbeat = heartbeat;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        event.joinMessage(Component.empty());
        this.heartbeat.addPlayer(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        event.quitMessage(Component.empty());
        this.heartbeat.removePlayer(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void removeFromHolder(final PlayerQuitEvent event) {
        this.playerHolder.remove(event.getPlayer());
    }
}
