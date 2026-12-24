package dev.lumenmp.paper.api.player;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.api.LumenEngine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.entity.Player;

public interface LumenPlayer {

    static LumenPlayer player(final Player player) {
        return LumenEngine.get().player(player);
    }

    Player player();

    void sendMessage(TranslationKey key, ComponentLike... args);

    Component render(TranslationKey key, ComponentLike... args);

    Component render(TranslatableComponent component);
}
