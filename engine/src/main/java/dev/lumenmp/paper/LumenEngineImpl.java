package dev.lumenmp.paper;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.paper.command.LampFactory;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import dev.lumenmp.paper.sidebar.SidebarService;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

final class LumenEngineImpl implements LumenEngine {

    private final LumenClient client;
    private final LumenPlayerHolder playerHolder;
    private final SidebarService sidebarService;

    LumenEngineImpl(
            final LumenClient client,
            final LumenPlayerHolder playerHolder,
            final SidebarService sidebarService) {
        this.client = client;
        this.playerHolder = playerHolder;
        this.sidebarService = sidebarService;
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
    public Lamp.Builder<BukkitCommandActor> lampBuilder(final JavaPlugin plugin) {
        return LampFactory.builder(plugin, this.client, this.playerHolder);
    }
}
