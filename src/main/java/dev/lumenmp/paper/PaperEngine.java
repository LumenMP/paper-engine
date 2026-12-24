package dev.lumenmp.paper;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.paper.listener.PlayerListener;
import dev.lumenmp.paper.listener.ServerLoadListener;
import dev.lumenmp.paper.server.ServerHeartbeat;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.UUID;

public final class PaperEngine extends JavaPlugin {

    private ServerHeartbeat heartbeat;

    private static String env(final String name) {
        final String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable " + name);
        }
        return value;
    }

    private String host() {
        final String ip = this.getServer().getIp();
        if (!ip.isBlank() && !ip.equals("0.0.0.0")) {
            return ip;
        }
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (final UnknownHostException exception) {
            throw new IllegalStateException(
                    "Could not resolve this machine's address, set server-ip in server.properties", exception);
        }
    }

    @Override
    public void onEnable() {
        final var client = new LumenClient(env("LUMEN_CLIENT_BASE_URL"), env("LUMEN_CLIENT_API_KEY"));
        final String serverType = env("LUMEN_SERVER_TYPE");
        final var server = new GameServer(
                serverType + "-" + UUID.randomUUID().toString().substring(0, 6),
                serverType,
                this.host(),
                this.getServer().getPort());

        this.heartbeat = new ServerHeartbeat(this, client.serverService(), server);
        final PluginManager pluginManager = this.getServer().getPluginManager();
        pluginManager.registerEvents(new ServerLoadListener(this.heartbeat), this);
        pluginManager.registerEvents(new PlayerListener(), this);
    }

    @Override
    public void onDisable() {
        if (this.heartbeat != null) {
            this.heartbeat.stop();
        }
    }
}
