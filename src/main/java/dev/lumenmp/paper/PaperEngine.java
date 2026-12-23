package dev.lumenmp.paper;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.paper.listener.ServerLoadListener;
import dev.lumenmp.paper.server.ServerHeartbeat;
import org.bukkit.plugin.java.JavaPlugin;

public final class PaperEngine extends JavaPlugin {

    private ServerHeartbeat heartbeat;

    private static String env(final String name) {
        final String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable " + name);
        }
        return value;
    }

    @Override
    public void onEnable() {
        final var client = new LumenClient(env("LUMEN_CLIENT_BASE_URL"), env("LUMEN_CLIENT_API_KEY"));
        final var server = new GameServer(
                env("LUMEN_SERVER_NAME"),
                env("LUMEN_SERVER_TYPE"),
                this.getServer().getIp(),
                this.getServer().getPort());

        this.heartbeat = new ServerHeartbeat(this, client.serverService(), server);
        this.getServer().getPluginManager().registerEvents(new ServerLoadListener(this.heartbeat), this);
    }

    @Override
    public void onDisable() {
        if (this.heartbeat != null) {
            this.heartbeat.stop();
        }
    }
}
