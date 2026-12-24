package dev.lumenmp.paper.sidebar;

import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;

import java.util.List;

@FunctionalInterface
public interface SidebarAdapter {

    List<Component> lines(final LumenPlayer player);
}
