package dev.lumenmp.paper.command;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.command.annotation.RequiredWeight;
import dev.lumenmp.paper.i18n.TranslationService;
import dev.lumenmp.paper.player.LumenPlayer;
import org.bukkit.plugin.Plugin;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;

import java.util.logging.Level;

import static net.kyori.adventure.text.Component.text;

@Command("lumen")
@RequiredWeight(200)
public final class LumenCommand {

    private static final TranslationKey RELOAD_KEY =
            TranslationKeys.COMMAND_KEY.append("lumen").append("translation").append("reload");

    private final Plugin plugin;
    private final TranslationService translationService;

    public LumenCommand(final Plugin plugin, final TranslationService translationService) {
        this.plugin = plugin;
        this.translationService = translationService;
    }

    @Subcommand("translation reload")
    public void reloadTranslations(final LumenPlayer sender) {
        this.plugin.getServer().getScheduler().runTaskAsynchronously(this.plugin, () -> this.reload(sender));
    }

    private void reload(final LumenPlayer sender) {
        final int count;
        try {
            count = this.translationService.reload();
        } catch (final RuntimeException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Failed to reload translations", e);
            sender.sendMessage(RELOAD_KEY.append("failure"));
            return;
        }

        this.plugin.getLogger().info("Reloaded " + count + " translations");
        sender.sendMessage(RELOAD_KEY.append("success"), text(count));
    }
}
