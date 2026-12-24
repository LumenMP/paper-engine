package dev.lumenmp.paper.player;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.paper.api.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.entity.Player;

import java.util.Optional;

public final class LumenPlayerImpl implements LumenPlayer {

    private final Player player;
    private final LumenClient client;

    public LumenPlayerImpl(final Player player, final LumenClient client) {
        this.player = player;
        this.client = client;
    }

    @Override
    public Player player() {
        return this.player;
    }

    @Override
    public void sendMessage(final TranslationKey key, final ComponentLike... args) {
        this.player.sendMessage(this.render(key, args));
    }

    @Override
    public Component render(final TranslationKey key, final ComponentLike... args) {
        return this.render(Component.translatable(key.key()).arguments(args));
    }

    @Override
    public Component render(final TranslatableComponent component) {
        final Optional<Profile> profileOptional =
                this.client.profileService().findProfileById(this.player.getUniqueId());
        return profileOptional
                .map(profile -> GlobalTranslator.render(component, profile.locale()))
                .orElse(component);
    }
}
