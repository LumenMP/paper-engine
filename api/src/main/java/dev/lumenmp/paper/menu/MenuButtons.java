package dev.lumenmp.paper.menu;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.player.LumenPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import xyz.xenondevs.invui.gui.IngredientPreset;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.BoundItem;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;

public final class MenuButtons {

    private static final TranslationKey BUTTON_KEY = TranslationKeys.BASE_KEY.append("menu.button");
    private static final TranslationKey PREVIOUS_PAGE_KEY = BUTTON_KEY.append("previous_page");
    private static final TranslationKey NEXT_PAGE_KEY = BUTTON_KEY.append("next_page");
    private static final TranslationKey PREVIOUS_MENU_KEY = BUTTON_KEY.append("previous_menu");

    private MenuButtons() {}

    public static IngredientPreset pagination(final ItemProvider filler) {
        return IngredientPreset.builder()
                .addIngredient('<', pageButton(PREVIOUS_PAGE_KEY, -1, filler))
                .addIngredient('>', pageButton(NEXT_PAGE_KEY, 1, filler))
                .build();
    }

    public static Item previousMenu(final Runnable openPreviousMenu) {
        return Item.builder()
                .setItemProvider(viewer -> icon(Material.ARROW, viewer, PREVIOUS_MENU_KEY))
                .addClickHandler(_ -> openPreviousMenu.run())
                .build();
    }

    private static BoundItem.Builder<PagedGui<?>> pageButton(
            final TranslationKey nameKey, final int pageOffset, final ItemProvider filler) {
        final Material material = pageOffset > 0 ? Material.LIME_DYE : Material.RED_DYE;
        return BoundItem.pagedBuilder()
                .setItemProvider((viewer, gui) -> hasPage(gui, gui.getPage() + pageOffset)
                        ? icon(material, viewer, nameKey)
                        : filler)
                .addClickHandler((_, gui, _) -> gui.setPage(gui.getPage() + pageOffset));
    }

    private static boolean hasPage(final PagedGui<?> gui, final int page) {
        return page >= 0 && page < gui.getPageCount();
    }

    private static ItemProvider icon(final Material material, final Player viewer, final TranslationKey nameKey) {
        return new ItemBuilder(material).setName(LumenPlayer.player(viewer).render(nameKey));
    }
}
