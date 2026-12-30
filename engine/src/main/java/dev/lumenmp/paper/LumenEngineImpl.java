package dev.lumenmp.paper;

import dev.kurai.actionbar.ActionbarService;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.paper.command.LampFactory;
import dev.lumenmp.paper.event.EventService;
import dev.lumenmp.paper.item.ItemService;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import dev.lumenmp.paper.sidebar.SidebarService;
import dev.lumenmp.paper.tablist.TabListService;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

import java.util.UUID;

final class LumenEngineImpl implements LumenEngine {

    private final UUID serverUniqueId;
    private final String serverName;
    private final LumenClient client;
    private final EventService eventService;
    private final ItemService itemService;
    private final LumenPlayerHolder playerHolder;
    private final ActionbarService actionbarService;
    private final SidebarService sidebarService;
    private final TabListService tabListService;

    LumenEngineImpl(
            final UUID serverUniqueId,
            final String serverName,
            final LumenClient client,
            final EventService eventService,
            final ItemService itemService,
            final LumenPlayerHolder playerHolder,
            final ActionbarService actionbarService,
            final SidebarService sidebarService,
            final TabListService tabListService) {
        this.serverUniqueId = serverUniqueId;
        this.serverName = serverName;
        this.client = client;
        this.eventService = eventService;
        this.itemService = itemService;
        this.playerHolder = playerHolder;
        this.actionbarService = actionbarService;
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
    public EventService eventService() {
        return this.eventService;
    }

    @Override
    public EventService eventService(final Plugin plugin) {
        return new EventService(plugin);
    }

    @Override
    public ItemService itemService() {
        return this.itemService;
    }

    @Override
    public LumenPlayer player(final Player player) {
        return this.playerHolder.player(player);
    }

    @Override
    public ActionbarService actionbarService() {
        return this.actionbarService;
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
