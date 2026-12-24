package dev.lumenmp.paper.server;

import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.client.server.ServerService;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.plugin.Plugin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ServerHeartbeat {

    private static final long INTERVAL_SECONDS = 5;

    private final Plugin plugin;
    private final ServerService serverService;
    private final GameServer server;
    private final Set<UUID> players = ConcurrentHashMap.newKeySet();
    private final AtomicBoolean updating = new AtomicBoolean();

    private ScheduledTask task;
    private boolean stopped;

    public ServerHeartbeat(final Plugin plugin, final ServerService serverService, final GameServer server) {
        this.plugin = plugin;
        this.serverService = serverService;
        this.server = server;
    }

    public void start() {
        this.plugin.getServer().getOnlinePlayers().forEach(player -> this.players.add(player.getUniqueId()));
        this.task = this.plugin
                .getServer()
                .getAsyncScheduler()
                .runAtFixedRate(this.plugin, _ -> this.send(), 0, INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    public void addPlayer(final UUID uniqueId) {
        this.players.add(uniqueId);
        this.update();
    }

    public void removePlayer(final UUID uniqueId) {
        this.players.remove(uniqueId);
        this.update();
    }

    private void update() {
        if (!this.updating.compareAndSet(false, true)) {
            return;
        }

        this.plugin.getServer().getAsyncScheduler().runNow(this.plugin, _ -> {
            this.updating.set(false);
            this.send();
        });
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
            this.serverService.heartbeat(this.server, Set.copyOf(this.players));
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
