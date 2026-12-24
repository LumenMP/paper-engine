package dev.lumenmp.paper;

import com.crowdin.client.Client;
import com.crowdin.client.core.model.Credentials;
import dev.kurai.i18n4j.TranslationStore;
import dev.kurai.i18n4j.adventure.BuiltinMiniMessageTranslator;
import dev.kurai.i18n4j.crowdin.CrowdinTranslationProvider;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.paper.api.LumenEngine;
import dev.lumenmp.paper.listener.PlayerListener;
import dev.lumenmp.paper.listener.ServerLoadListener;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import dev.lumenmp.paper.server.ServerHeartbeat;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.UUID;

public final class PaperEngine extends JavaPlugin {

    private LumenClient client;
    private ServerHeartbeat heartbeat;
    private Lamp<BukkitCommandActor> lamp;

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

    private void loadTranslations() {
        final var translationProvider = new CrowdinTranslationProvider(Long.parseLong(env("CROWDIN_PROJECT_ID")));
        final var translations =
                translationProvider.provideTranslations(new Client(new Credentials(env("CROWDIN_TOKEN"), null)));
        this.getLogger().info("Loaded " + translations.size() + " translations");

        final TranslationStore translationStore = TranslationStore.translationStore();
        translationStore.insertMany(translations);
        GlobalTranslator.translator().addSource(new BuiltinMiniMessageTranslator(translationStore));
    }

    @Override
    public void onEnable() {
        this.loadTranslations();

        this.client = new LumenClient(
                env("LUMEN_CLIENT_BASE_URL"),
                env("LUMEN_CLIENT_API_KEY"),
                System.getenv("LUMEN_CLIENT_REDIS_URL"));
        final String serverType = env("LUMEN_SERVER_TYPE");
        final var server = new GameServer(
                serverType + "-" + UUID.randomUUID().toString().substring(0, 6),
                serverType,
                this.host(),
                this.getServer().getPort());

        this.heartbeat = new ServerHeartbeat(this, this.client.serverService(), server);
        final var playerHolder = new LumenPlayerHolder(this.client);
        final PluginManager pluginManager = this.getServer().getPluginManager();
        pluginManager.registerEvents(new ServerLoadListener(this.heartbeat), this);
        pluginManager.registerEvents(new PlayerListener(playerHolder), this);

        final LumenEngine engine = new LumenEngineImpl(this.client, playerHolder);
        this.getServer().getServicesManager().register(LumenEngine.class, engine, this, ServicePriority.Normal);

        this.lamp = engine.lampBuilder(this).build();
    }

    @Override
    public void onDisable() {
        if (this.heartbeat != null) {
            this.heartbeat.stop();
        }

        if (this.client != null) {
            this.client.close();
        }
    }
}
