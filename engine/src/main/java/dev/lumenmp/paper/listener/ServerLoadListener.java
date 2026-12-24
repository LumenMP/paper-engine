package dev.lumenmp.paper.listener;

import dev.lumenmp.paper.server.ServerHeartbeat;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;

public final class ServerLoadListener implements Listener {

    private final ServerHeartbeat heartbeat;

    public ServerLoadListener(final ServerHeartbeat heartbeat) {
        this.heartbeat = heartbeat;
    }

    @EventHandler
    public void onServerLoad(final ServerLoadEvent event) {
        this.heartbeat.start();
    }
}
