package dev.lumenmp.paper.sidebar;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import net.megavex.scoreboardlibrary.api.ScoreboardLibrary;
import net.megavex.scoreboardlibrary.api.sidebar.Sidebar;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SidebarServiceImpl implements SidebarService {

    private final Map<Player, PlayerSidebar> sidebars = new ConcurrentHashMap<>();
    private final Logger logger;
    private final LumenClient client;
    private final LumenPlayerHolder playerHolder;
    private final ScoreboardLibrary scoreboardLibrary;

    public SidebarServiceImpl(
            final Logger logger,
            final LumenClient client,
            final LumenPlayerHolder playerHolder,
            final ScoreboardLibrary scoreboardLibrary) {
        this.logger = logger;
        this.client = client;
        this.playerHolder = playerHolder;
        this.scoreboardLibrary = scoreboardLibrary;
    }

    @Override
    public void title(final Player player, final SidebarTitleAdapter adapter) {
        this.update(player, sidebar -> sidebar.title(adapter));
    }

    @Override
    public void lines(final Player player, final SidebarAdapter adapter) {
        this.update(player, sidebar -> sidebar.lines(adapter));
    }

    @Override
    public void hide(final Player player) {
        final PlayerSidebar sidebar = this.sidebars.remove(player);
        if (sidebar != null) {
            sidebar.close();
        }
    }

    public void refresh() {
        this.sidebars.forEach((player, sidebar) -> {
            try {
                sidebar.refresh();
            } catch (final RuntimeException exception) {
                this.logger.log(
                        Level.SEVERE, "Hiding the sidebar of " + player.getName() + ", its adapter failed", exception);
                this.hide(player);
            }
        });
    }

    private void update(final Player player, final Consumer<PlayerSidebar> action) {
        if (player.isOnline()) {
            action.accept(this.sidebars.computeIfAbsent(player, this::createSidebar));
        }
    }

    private PlayerSidebar createSidebar(final Player player) {
        final Sidebar sidebar = this.scoreboardLibrary.createSidebar(Sidebar.MAX_LINES, this.profileLocale(player));
        sidebar.addPlayer(player);
        return new PlayerSidebar(this.playerHolder.player(player), sidebar);
    }

    private Locale profileLocale(final Player player) {
        return this.client.profileService()
                .findProfileById(player.getUniqueId())
                .map(Profile::locale)
                .orElse(null);
    }
}
