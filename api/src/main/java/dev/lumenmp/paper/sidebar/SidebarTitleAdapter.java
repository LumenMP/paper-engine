package dev.lumenmp.paper.sidebar;

import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;

@FunctionalInterface
public interface SidebarTitleAdapter {

    Component title(final LumenPlayer player);
}
