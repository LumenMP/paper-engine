package dev.lumenmp.paper.menu;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.window.Window;

public final class PagedWindows {

    private PagedWindows() {}

    public static Window create(final LumenPlayer viewer, final TranslationKey titleKey, final PagedGui<?> gui) {
        final Window window = Window.builder()
                .setViewer(viewer.player())
                .setTitleSupplier(() -> title(viewer, titleKey, gui))
                .setUpperGui(gui)
                .build();
        gui.addPageChangeHandler((_, _) -> window.updateTitle());
        gui.addPageCountChangeHandler((_, _) -> window.updateTitle());
        return window;
    }

    private static Component title(final LumenPlayer viewer, final TranslationKey titleKey, final PagedGui<?> gui) {
        final int currentPage = gui.getPage() + 1;
        final int totalPages = Math.max(1, gui.getPageCount());
        return viewer.render(titleKey, Component.text(currentPage), Component.text(totalPages));
    }
}
