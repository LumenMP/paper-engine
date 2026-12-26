package dev.lumenmp.paper.tablist;

import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;

public interface TabListHeaderAdapter {

    Component provideHeader(final LumenPlayer player);
}
