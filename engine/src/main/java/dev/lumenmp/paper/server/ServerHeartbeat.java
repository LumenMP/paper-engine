package dev.lumenmp.paper.server;

import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.client.server.ServerService;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

public final class ServerHeartbeat {

    private static final long INTERVAL_SECONDS = 5;

    private final Plugin plugin;
    private final ServerService serverService;
    private final GameServer server;

    private ScheduledTask task;
    private boolean stopped;

    public ServerHeartbeat(final Plugin plugin, final ServerService serverService, final GameServer server) {
        this.plugin = plugin;
        this.serverService = serverService;
        this.server = server;
    }

    public void start() {
        this.task = this.plugin
                .getServer()
                .getAsyncScheduler()
                .runAtFixedRate(this.plugin, _ -> this.send(), 0, INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    public void stop() {
        if (this.task == null) {
            return;
        }

        this.task.cancel();
        this.remove();
    }

    private synchronized void send() {
        if (this.stopped) {
            return;
        }

        try {
            this.serverService.heartbeat(this.server);
        } catch (final LumenException e) {
            this.plugin.getLogger().warning("Could not send the heartbeat: " + e.getMessage());
        }
    }

    private synchronized void remove() {
        this.stopped = true;
        try {
            this.serverService.remove(this.server.name());
        } catch (final LumenException e) {
            this.plugin.getLogger().warning("Could not unregister the server: " + e.getMessage());
        }
    }
}
