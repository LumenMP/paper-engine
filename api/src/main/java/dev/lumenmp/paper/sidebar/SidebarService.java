package dev.lumenmp.paper.sidebar;

import org.bukkit.entity.Player;

public interface SidebarService {

    void title(final Player player, final SidebarTitleAdapter adapter);

    void lines(final Player player, final SidebarAdapter adapter);

    void hide(final Player player);
}
