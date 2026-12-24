package dev.lumenmp.paper.sidebar;

import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.GlobalTranslator;
import net.megavex.scoreboardlibrary.api.sidebar.Sidebar;

import java.util.List;
import java.util.Locale;

final class PlayerSidebar {

    private final LumenPlayer player;
    private final Sidebar sidebar;
    private SidebarTitleAdapter titleAdapter;
    private SidebarAdapter adapter;

    PlayerSidebar(final LumenPlayer player, final Sidebar sidebar) {
        this.player = player;
        this.sidebar = sidebar;
    }

    void title(final SidebarTitleAdapter titleAdapter) {
        this.titleAdapter = titleAdapter;
    }

    void lines(final SidebarAdapter adapter) {
        this.adapter = adapter;
    }

    void refresh() {
        if (this.titleAdapter != null) {
            final Component title = this.titleAdapter.title(this.player);
            if (this.sidebar.closed()) {
                return;
            }
            this.applyTitle(title);
        }
        if (this.adapter != null) {
            final List<Component> lines = this.adapter.lines(this.player);
            if (this.sidebar.closed()) {
                return;
            }
            this.applyLines(lines);
        }
    }

    void close() {
        this.sidebar.close();
    }

    private void applyTitle(final Component title) {
        final Locale locale = this.sidebar.locale();
        this.sidebar.title(locale == null ? title : GlobalTranslator.render(title, locale));
    }

    private void applyLines(final List<Component> lines) {
        if (lines.size() > Sidebar.MAX_LINES) {
            throw new IllegalArgumentException(
                    "A sidebar holds at most " + Sidebar.MAX_LINES + " lines, got " + lines.size());
        }
        for (int index = 0; index < Sidebar.MAX_LINES; index++) {
            this.sidebar.line(index, index < lines.size() ? lines.get(index) : null);
        }
    }
}
