package dev.lumenmp.paper.menu.profile;

import com.google.common.collect.Lists;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.player.LumenPlayer;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.Nullable;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.window.Window;

import static net.kyori.adventure.text.Component.*;

public final class ProfileMenu {

    private static final TranslationKey PROFILE_MENU = TranslationKeys.MENU_KEY.append("profile");
    private static final TranslationKey PLAYER_INFORMATION = PROFILE_MENU.append("information");
    private static final TranslationKey INFORMATION_LORE = PLAYER_INFORMATION.append("lore");

    private final LumenPlayer player;
    private final Profile profile;
    private final RankType rankType;
    private final @Nullable Runnable openPreviousMenu;

    public ProfileMenu(final LumenPlayer player, final Profile profile, final RankType rankType) {
        this(player, profile, rankType, null);
    }

    public ProfileMenu(
            final LumenPlayer player,
            final Profile profile,
            final RankType rankType,
            final @Nullable Runnable openPreviousMenu) {
        this.player = player;
        this.profile = profile;
        this.rankType = rankType;
        this.openPreviousMenu = openPreviousMenu;
    }

    public void open() {
        final ItemProvider primaryFiller = new ItemBuilder(Material.YELLOW_STAINED_GLASS_PANE).hideTooltip(true);
        final ItemProvider secondaryFiller = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).hideTooltip(true);
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # @ . . . @ # #",
                        "# @ . . . . . @ #",
                        ". . . . . . . . .",
                        "# @ . . . . . @ #",
                        "# # @ . . . @ # #")
                .addIngredient('#', primaryFiller)
                .addIngredient('@', secondaryFiller)
                .build();

        gui.setItem(4, this.informationItem());
        if (this.profile.id().equals(this.player.player().getUniqueId())) {
            gui.setItem(22, this.languageItem());
        }
        if (this.openPreviousMenu != null) {
            gui.setItem(40, MenuButtons.previousMenu(this.openPreviousMenu));
        }

        final Window window = Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(PROFILE_MENU.append("title"), text(this.profile.name())))
                .setUpperGui(gui)
                .build();
        window.open();
    }

    private Item languageItem() {
        final ItemProvider icon = new ItemBuilder(Material.WRITABLE_BOOK)
                .setCustomName(this.player.render(PROFILE_MENU.append("language.name")));
        return Item.builder()
                .setItemProvider(icon)
                .addClickHandler(_ -> new LanguageMenu(this.player, this.profile, this::open).open())
                .build();
    }

    private Item informationItem() {
        final Component rank = this.player.render(translatable(this.rankType.displayKey()));
        final ItemProvider head = new ItemBuilder(ItemType.PLAYER_HEAD)
                .set(
                        DataComponentTypes.PROFILE,
                        ResolvableProfile.resolvableProfile()
                                .uuid(this.profile.id())
                                .build())
                .hideTooltip(DataComponentTypes.PROFILE)
                .setCustomName(this.player.render(PLAYER_INFORMATION.append("name"), text(this.profile.name())))
                .setLore(Lists.newArrayList(
                        empty(),
                        this.player.render(INFORMATION_LORE.append("rank"), rank),
                        this.player.render(INFORMATION_LORE.append("coins"), text(this.profile.coins())),
                        this.player.render(
                                INFORMATION_LORE.append("hosting_tickets"),
                                this.rankType.unlimitedHostingTickets()
                                        ? text("∞")
                                        : text(this.profile.hostingTickets())),
                        empty(),
                        this.player.render(INFORMATION_LORE.append("view_name_history")),
                        empty()));
        return Item.builder()
                .setItemProvider(head)
                .addClickHandler(_ -> new NameHistoryMenu(this.player, this.profile, this::open).open())
                .build();
    }
}
