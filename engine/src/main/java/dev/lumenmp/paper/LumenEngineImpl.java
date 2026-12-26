package dev.lumenmp.paper;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.paper.command.LampFactory;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import dev.lumenmp.paper.sidebar.SidebarService;
import dev.lumenmp.paper.tablist.TabListService;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

import java.util.UUID;

final class LumenEngineImpl implements LumenEngine {

    private final UUID serverUniqueId;
    private final String serverName;
    private final LumenClient client;
    private final LumenPlayerHolder playerHolder;
    private final SidebarService sidebarService;
    private final TabListService tabListService;

    LumenEngineImpl(
            final UUID serverUniqueId,
            final String serverName,
            final LumenClient client,
            final LumenPlayerHolder playerHolder,
            final SidebarService sidebarService,
            final TabListService tabListService) {
        this.serverUniqueId = serverUniqueId;
        this.serverName = serverName;
        this.client = client;
        this.playerHolder = playerHolder;
        this.sidebarService = sidebarService;
        this.tabListService = tabListService;
    }

    @Override
    public UUID serverUniqueId() {
        return this.serverUniqueId;
    }

    @Override
    public String serverName() {
        return this.serverName;
    }

    @Override
    public LumenClient client() {
        return this.client;
    }

    @Override
    public LumenPlayer player(final Player player) {
        return this.playerHolder.player(player);
    }

    @Override
    public SidebarService sidebarService() {
        return this.sidebarService;
    }

    @Override
    public TabListService tabListService() {
        return this.tabListService;
    }

    @Override
    public Lamp.Builder<BukkitCommandActor> lampBuilder(final JavaPlugin plugin) {
        return LampFactory.builder(plugin, this.client, this.playerHolder);
    }
}
