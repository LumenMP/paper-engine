package dev.lumenmp.paper.api;

import dev.lumenmp.client.profile.ProfileService;
import dev.lumenmp.client.rank.RankService;
import dev.lumenmp.client.rank.type.RankTypeService;
import dev.lumenmp.client.server.ServerService;
import dev.lumenmp.paper.api.player.LumenPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public interface LumenEngine {

    static LumenEngine get() {
        final LumenEngine engine = Bukkit.getServicesManager().load(LumenEngine.class);
        if (engine == null) {
            throw new IllegalStateException("Paper-Engine is not enabled");
        }
        return engine;
    }

    ProfileService profileService();

    RankService rankService();

    RankTypeService rankTypeService();

    ServerService serverService();

    LumenPlayer player(Player player);

    Lamp.Builder<BukkitCommandActor> lampBuilder(JavaPlugin plugin);
}
