package dev.lumenmp.paper.tablist;

import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class TabListUpdaterTask implements Runnable {

    private final LumenPlayerHolder playerHolder;
    private final TabListService service;

    public TabListUpdaterTask(final LumenPlayerHolder playerHolder, final TabListService service) {
        this.playerHolder = playerHolder;
        this.service = service;
    }

    @Override
    public void run() {
        final TabListFooterAdapter footerAdapter = this.service.footerAdapter();
        final TabListHeaderAdapter headerAdapter = this.service.headerAdapter();

        for (final Player player : Bukkit.getOnlinePlayers()) {
            final LumenPlayer lumenPlayer = this.playerHolder.player(player);
            if (footerAdapter != null) {
                player.sendPlayerListFooter(footerAdapter.provideFooter(lumenPlayer));
            }

            if (headerAdapter != null) {
                player.sendPlayerListHeader(headerAdapter.provideHeader(lumenPlayer));
            }
        }
    }
}
