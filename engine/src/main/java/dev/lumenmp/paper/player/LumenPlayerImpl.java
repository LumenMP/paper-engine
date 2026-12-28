package dev.lumenmp.paper.player;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public final class LumenPlayerImpl implements LumenPlayer {

    private final UUID uuid;
    private final LumenClient client;

    public LumenPlayerImpl(final UUID uuid, final LumenClient client) {
        this.uuid = uuid;
        this.client = client;
    }

    @Override
    public @Nullable Player player() {
        return Bukkit.getPlayer(this.uuid);
    }

    @Override
    public void sendMessage(final TranslationKey key, final ComponentLike... args) {
        final Player player = this.player();
        if (player != null) {
            player.sendMessage(this.render(key, args));
        }
    }

    @Override
    public Component render(final TranslationKey key, final ComponentLike... args) {
        return this.render(Component.translatable(key.key()).arguments(args));
    }

    @Override
    public Component render(final TranslatableComponent component) {
        final Optional<Profile> profileOptional =
                this.client.profileService().findProfileById(this.uuid);
        return profileOptional
                .map(profile -> GlobalTranslator.render(component, profile.locale()))
                .orElse(component);
    }
}
