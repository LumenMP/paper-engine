package dev.lumenmp.paper;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.ProfileService;
import dev.lumenmp.client.rank.RankService;
import dev.lumenmp.client.rank.type.RankTypeService;
import dev.lumenmp.client.server.ServerService;
import dev.lumenmp.paper.api.LumenEngine;
import dev.lumenmp.paper.api.player.LumenPlayer;
import dev.lumenmp.paper.command.LampFactory;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

final class LumenEngineImpl implements LumenEngine {

    private final LumenClient client;
    private final LumenPlayerHolder playerHolder;

    LumenEngineImpl(final LumenClient client, final LumenPlayerHolder playerHolder) {
        this.client = client;
        this.playerHolder = playerHolder;
    }

    @Override
    public ProfileService profileService() {
        return this.client.profileService();
    }

    @Override
    public RankService rankService() {
        return this.client.rankService();
    }

    @Override
    public RankTypeService rankTypeService() {
        return this.client.rankTypeService();
    }

    @Override
    public ServerService serverService() {
        return this.client.serverService();
    }

    @Override
    public LumenPlayer player(final Player player) {
        return this.playerHolder.player(player);
    }

    @Override
    public Lamp.Builder<BukkitCommandActor> lampBuilder(final JavaPlugin plugin) {
        return LampFactory.builder(plugin, this.client, this.playerHolder);
    }
}
