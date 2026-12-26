package dev.lumenmp.paper;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.paper.sidebar.SidebarService;
import dev.lumenmp.paper.tablist.TabListService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

import java.util.UUID;

public interface LumenEngine {

    static LumenEngine get() {
        final LumenEngine engine = Bukkit.getServicesManager().load(LumenEngine.class);
        if (engine == null) {
            throw new IllegalStateException("Paper-Engine is not enabled");
        }
        return engine;
    }

    UUID serverUniqueId();

    String serverName();

    LumenClient client();

    LumenPlayer player(Player player);

    SidebarService sidebarService();

    TabListService tabListService();

    Lamp.Builder<BukkitCommandActor> lampBuilder(JavaPlugin plugin);
}
