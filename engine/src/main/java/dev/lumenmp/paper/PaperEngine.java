package dev.lumenmp.paper;

import com.crowdin.client.Client;
import com.crowdin.client.core.model.Credentials;
import dev.kurai.actionbar.ActionbarService;
import dev.kurai.actionbar.update.configuration.ActionbarUpdateConfiguration;
import dev.kurai.i18n4j.crowdin.CrowdinTranslationProvider;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.paper.command.LumenCommand;
import dev.lumenmp.paper.command.PlayerCommands;
import dev.lumenmp.paper.event.EventService;
import dev.lumenmp.paper.i18n.TranslationService;
import dev.lumenmp.paper.item.ItemServiceImpl;
import dev.lumenmp.paper.listener.ChatListener;
import dev.lumenmp.paper.listener.ItemListener;
import dev.lumenmp.paper.listener.PlayerListener;
import dev.lumenmp.paper.listener.ServerLoadListener;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import dev.lumenmp.paper.server.ServerHeartbeat;
import dev.lumenmp.paper.sidebar.SidebarServiceImpl;
import dev.lumenmp.paper.tablist.BuiltinTabList;
import dev.lumenmp.paper.tablist.TabListServiceImpl;
import dev.lumenmp.paper.tablist.TabListUpdaterTask;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.megavex.scoreboardlibrary.api.ScoreboardLibrary;
import net.megavex.scoreboardlibrary.api.exception.NoPacketAdapterAvailableException;
import net.megavex.scoreboardlibrary.api.noop.NoopScoreboardLibrary;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import xyz.xenondevs.invui.InvUI;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.UUID;

import static net.kyori.adventure.text.Component.text;

public final class PaperEngine extends JavaPlugin {

    private static final JoinConfiguration ACTIONBAR_SEPARATOR =
            JoinConfiguration.separator(text(" ┃ ", NamedTextColor.DARK_GRAY));

    private LumenClient client;
    private ServerHeartbeat heartbeat;
    private ScoreboardLibrary scoreboardLibrary;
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

    private ScoreboardLibrary loadScoreboardLibrary() {
        try {
            return ScoreboardLibrary.loadScoreboardLibrary(this);
        } catch (final NoPacketAdapterAvailableException exception) {
            this.getLogger().warning("Unsupported server version, scoreboards will not be displayed");
            return new NoopScoreboardLibrary();
        }
    }

    @Override
    public void onEnable() {
        InvUI.getInstance().setPlugin(this);
        final var translationService = new TranslationService(
                new CrowdinTranslationProvider(Long.parseLong(env("CROWDIN_PROJECT_ID"))),
                new Client(new Credentials(env("CROWDIN_TOKEN"), null)));
        this.getLogger().info("Loaded " + translationService.reload() + " translations");

        this.client = new LumenClient(
                env("LUMEN_CLIENT_BASE_URL"), env("LUMEN_CLIENT_API_KEY"), System.getenv("LUMEN_CLIENT_REDIS_URL"));
        final String serverType = env("LUMEN_SERVER_TYPE");
        final UUID serverUniqueId = UUID.randomUUID();
        final var server = new GameServer(
                serverType + "-" + serverUniqueId.toString().substring(0, 6),
                serverType,
                this.host(),
                this.getServer().getPort());

        this.heartbeat = new ServerHeartbeat(this, this.client.serverService(), server);
        this.scoreboardLibrary = this.loadScoreboardLibrary();
        final var playerHolder = new LumenPlayerHolder(this.client);
        final var sidebarService =
                new SidebarServiceImpl(this.getLogger(), this.client, playerHolder, this.scoreboardLibrary);
        final ActionbarService actionbarService = ActionbarService.actionbarService(
                this, player -> player, ACTIONBAR_SEPARATOR, ActionbarUpdateConfiguration.EVERY_TICK);

        final BukkitScheduler scheduler = this.getServer().getScheduler();
        scheduler.runTaskTimer(this, sidebarService::refresh, 1L, 1L);
        final PluginManager pluginManager = this.getServer().getPluginManager();
        pluginManager.registerEvents(new ServerLoadListener(this.heartbeat), this);
        pluginManager.registerEvents(
                new PlayerListener(playerHolder, this.heartbeat, actionbarService, sidebarService), this);
        pluginManager.registerEvents(new ChatListener(this.getLogger(), this.client, playerHolder), this);

        final var eventService = new EventService(this);
        final var itemService = new ItemServiceImpl(this, eventService);
        eventService.registerListener(new ItemListener(itemService, playerHolder));

        final var tabListService = new TabListServiceImpl();
        scheduler.runTaskTimerAsynchronously(this, new TabListUpdaterTask(playerHolder, tabListService), 1, 1);

        final LumenEngine engine = new LumenEngineImpl(
                serverUniqueId,
                server.name(),
                this.client,
                eventService,
                itemService,
                playerHolder,
                actionbarService,
                sidebarService,
                tabListService);
        this.getServer().getServicesManager().register(LumenEngine.class, engine, this, ServicePriority.Normal);

        tabListService.install(new BuiltinTabList(engine));

        this.lamp = engine.lampBuilder(this).build();
        this.lamp.register(new PlayerCommands(this.client), new LumenCommand(this, translationService));
    }

    @Override
    public void onDisable() {
        if (this.heartbeat != null) {
            this.heartbeat.stop();
        }

        if (this.scoreboardLibrary != null) {
            this.scoreboardLibrary.close();
        }

        if (this.client != null) {
            this.client.close();
        }
    }
}
