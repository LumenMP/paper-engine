package dev.lumenmp.paper.menu.profile;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.paper.TranslationKeys;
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

import static net.kyori.adventure.text.Component.text;

public final class ProfileMenu {

    private static final TranslationKey PROFILE_MENU = TranslationKeys.MENU_KEY.append("profile");
    private static final TranslationKey PLAYER_INFORMATION = PROFILE_MENU.append("information");

    private final LumenPlayer player;
    private final Profile profile;

    public ProfileMenu(final LumenPlayer player, final Profile profile) {
        this.player = player;
        this.profile = profile;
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

        gui.setItem(
                4,
                Item.simple(new ItemBuilder(ItemType.PLAYER_HEAD)
                        .set(
                                DataComponentTypes.PROFILE,
                                ResolvableProfile.resolvableProfile()
                                        .uuid(this.profile.id())
                                        .build())
                        .hideTooltip(DataComponentTypes.PROFILE)
                        .setCustomName(
                                this.player.render(PLAYER_INFORMATION.append("name"), text(this.profile.name())))));

        final Window window = Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(PROFILE_MENU.append("title"), text(this.profile.name())))
                .setUpperGui(gui)
                .build();
        window.open();
    }
}
