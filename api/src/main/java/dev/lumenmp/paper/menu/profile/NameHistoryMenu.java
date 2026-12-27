package dev.lumenmp.paper.menu.profile;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.profile.NameEntry;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.menu.PagedWindows;
import dev.lumenmp.paper.player.LumenPlayer;
import org.bukkit.Material;
import xyz.xenondevs.invui.gui.Markers;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static net.kyori.adventure.text.Component.*;

public final class NameHistoryMenu {

    private static final TranslationKey NAME_HISTORY_MENU = TranslationKeys.MENU_KEY.append("name_history");
    private static final TranslationKey ENTRY = NAME_HISTORY_MENU.append("entry");

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy 'at' HH:mm").withZone(ZoneOffset.UTC);

    private final LumenPlayer player;
    private final Profile profile;
    private final Runnable openPreviousMenu;

    public NameHistoryMenu(final LumenPlayer player, final Profile profile, final Runnable openPreviousMenu) {
        this.player = player;
        this.profile = profile;
        this.openPreviousMenu = openPreviousMenu;
    }

    public void open() {
        final ItemProvider primaryFiller = new ItemBuilder(Material.YELLOW_STAINED_GLASS_PANE).hideTooltip(true);
        final ItemProvider secondaryFiller = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).hideTooltip(true);
        final List<NameEntry> newestFirst = this.profile.nameHistory().reversed();
        final List<Item> entries = newestFirst.stream()
                .map(entry -> this.entryItem(entry, entry.equals(newestFirst.getFirst())))
                .toList();
        final PagedGui<Item> gui = PagedGui.itemsBuilder()
                .setStructure(
                        "# # @ @ @ @ @ # #",
                        "# x x x x x x x #",
                        "# # < @ b @ > # #")
                .addIngredient('#', primaryFiller)
                .addIngredient('@', secondaryFiller)
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('b', MenuButtons.previousMenu(this.openPreviousMenu))
                .applyPreset(MenuButtons.pagination(secondaryFiller))
                .setContent(entries)
                .build();

        PagedWindows.create(this.player, NAME_HISTORY_MENU.append("title"), gui).open();
    }

    private Item entryItem(final NameEntry entry, final boolean mostRecent) {
        return Item.simple(new ItemBuilder(Material.NAME_TAG)
                .setGlint(mostRecent)
                .setCustomName(this.player.render(ENTRY.append("name"), text(entry.name())))
                .setLore(List.of(this.player.render(
                        ENTRY.append("lore.first_login"), text(DATE_FORMATTER.format(entry.firstLogin()))))));
    }
}
