package dev.lumenmp.paper.menu.navigation;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.menu.profile.ProfileMenu;
import dev.lumenmp.paper.player.LumenPlayer;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import org.bukkit.Material;
import org.bukkit.inventory.ItemType;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.window.Window;

import java.util.UUID;

public final class NavigationMenu {

    private static final TranslationKey NAVIGATION_MENU = TranslationKeys.MENU_KEY.append("navigation");
    private static final TranslationKey PROFILE_BUTTON = NAVIGATION_MENU.append("profile");

    private final LumenPlayer player;

    public NavigationMenu(final LumenPlayer player) {
        this.player = player;
    }

    public void open() {
        final ItemProvider primaryFiller = new ItemBuilder(Material.YELLOW_STAINED_GLASS_PANE).hideTooltip(true);
        final ItemProvider secondaryFiller = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).hideTooltip(true);
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # @ . . . @ # #",
                        "# @ p . . . . @ #",
                        ". . . . . . . . .",
                        "# @ . . . . . @ #",
                        "# # @ . . . @ # #")
                .addIngredient('#', primaryFiller)
                .addIngredient('@', secondaryFiller)
                .addIngredient('p', this.profileButton())
                .build();

        Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(NAVIGATION_MENU.append("title")))
                .setUpperGui(gui)
                .build()
                .open();
    }

    private Item profileButton() {
        final ItemProvider head = new ItemBuilder(ItemType.PLAYER_HEAD)
                .set(
                        DataComponentTypes.PROFILE,
                        ResolvableProfile.resolvableProfile()
                                .uuid(this.player.player().getUniqueId())
                                .build())
                .hideTooltip(DataComponentTypes.PROFILE)
                .setCustomName(this.player.render(PROFILE_BUTTON.append("name")));
        return Item.builder()
                .setItemProvider(head)
                .addClickHandler(_ -> this.openProfile())
                .build();
    }

    private void openProfile() {
        final LumenClient client = LumenEngine.get().client();
        final UUID playerId = this.player.player().getUniqueId();
        final Profile profile =
                client.profileService().findProfileById(playerId).orElseThrow();
        final RankType rankType = client.rankService().findPrimaryRankTypeByOwner(playerId);
        new ProfileMenu(this.player, profile, rankType, this::open).open();
    }
}
