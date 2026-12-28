package dev.lumenmp.paper.menu.profile;

import com.destroystokyo.paper.profile.ProfileProperty;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.language.Language;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.menu.PagedWindows;
import dev.lumenmp.paper.player.LumenPlayer;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemType;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.xenondevs.invui.gui.Markers;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.window.Window;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

import static net.kyori.adventure.text.Component.text;

public final class LanguageMenu {

    private static final TranslationKey LANGUAGE_MENU = TranslationKeys.MENU_KEY.append("language");
    private static final TranslationKey ENTRY = LANGUAGE_MENU.append("entry");
    private static final TranslationKey ENTRY_LORE = ENTRY.append("lore");

    private final LumenPlayer player;
    private final Profile profile;
    private final Runnable openPreviousMenu;

    private List<Language> languages = List.of();
    private Window window;
    private boolean saving;

    public LanguageMenu(final LumenPlayer player, final Profile profile, final Runnable openPreviousMenu) {
        this.player = player;
        this.profile = profile;
        this.openPreviousMenu = openPreviousMenu;
    }

    public void open() {
        final JavaPlugin plugin = JavaPlugin.getProvidingPlugin(LanguageMenu.class);
        plugin.getServer().getAsyncScheduler().runNow(plugin, _ -> {
            try {
                final List<Language> found = LumenEngine.get().client().languageService().findLanguages();
                this.runOnPlayerThread(plugin, () -> this.show(found));
            } catch (final LumenException exception) {
                plugin.getLogger().log(Level.WARNING, "Could not load the available languages", exception);
            }
        });
    }

    private void show(final List<Language> availableLanguages) {
        this.languages = availableLanguages;
        this.show();
    }

    private void show() {
        final ItemProvider primaryFiller = new ItemBuilder(Material.YELLOW_STAINED_GLASS_PANE).hideTooltip(true);
        final ItemProvider secondaryFiller = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).hideTooltip(true);
        final List<Item> entries =
                this.languages.stream().map(this::languageItem).toList();
        final PagedGui<Item> gui = PagedGui.itemsBuilder()
                .setStructure(
                        "# # @ @ @ @ @ # #",
                        "# @ x x x x x @ #",
                        "# # < @ b @ > # #")
                .addIngredient('#', primaryFiller)
                .addIngredient('@', secondaryFiller)
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('b', MenuButtons.previousMenu(this.openPreviousMenu))
                .applyPreset(MenuButtons.pagination(secondaryFiller))
                .setContent(entries)
                .build();

        this.window = PagedWindows.create(this.player, LANGUAGE_MENU.append("title"), gui);
        this.window.open();
    }

    private Item languageItem(final Language language) {
        final boolean selected = this.isSelected(language);
        final ItemProvider head = new ItemBuilder(ItemType.PLAYER_HEAD)
                .set(DataComponentTypes.PROFILE, headProfile(language.headTexture()))
                .hideTooltip(DataComponentTypes.PROFILE)
                .setGlint(selected)
                .setCustomName(this.player.render(ENTRY.append("name"), text(nativeName(language.locale()))))
                .setLore(List.of(this.player.render(ENTRY_LORE.append(selected ? "selected" : "select"))));
        return Item.builder()
                .setItemProvider(head)
                .addClickHandler(_ -> this.select(language))
                .build();
    }

    private boolean isSelected(final Language language) {
        return language.locale().equals(this.profile.locale());
    }

    private void select(final Language language) {
        if (this.saving || this.isSelected(language)) {
            return;
        }
        this.saving = true;

        final JavaPlugin plugin = JavaPlugin.getProvidingPlugin(LanguageMenu.class);
        plugin.getServer().getAsyncScheduler().runNow(plugin, _ -> {
            final boolean saved = this.saveLocale(plugin, language.locale());
            this.runOnPlayerThread(plugin, () -> this.finishSaving(language, saved));
        });
    }

    private void runOnPlayerThread(final JavaPlugin plugin, final Runnable action) {
        final Player viewer = this.player.player();
        if (viewer != null) {
            viewer.getScheduler().run(plugin, _ -> action.run(), null);
        }
    }

    private boolean saveLocale(final JavaPlugin plugin, final Locale locale) {
        try {
            LumenEngine.get().client().profileService().updateLocale(this.profile.id(), locale);
            return true;
        } catch (final LumenException exception) {
            plugin.getLogger()
                    .log(Level.WARNING, "Could not save the language of " + this.profile.name(), exception);
            return false;
        }
    }

    private void finishSaving(final Language language, final boolean saved) {
        this.saving = false;
        if (!saved) {
            return;
        }

        this.profile.locale(language.locale());
        if (this.window.isOpen()) {
            this.show();
        }
    }

    private static String nativeName(final Locale locale) {
        final String name = locale.getDisplayName(locale);
        return name.substring(0, 1).toUpperCase(locale) + name.substring(1);
    }

    private static ResolvableProfile headProfile(final String headTexture) {
        final String textures = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/%s\"}}}"
                .formatted(headTexture);
        final String encodedTextures = Base64.getEncoder().encodeToString(textures.getBytes(StandardCharsets.UTF_8));
        return ResolvableProfile.resolvableProfile()
                .addProperty(new ProfileProperty("textures", encodedTextures))
                .build();
    }
}
