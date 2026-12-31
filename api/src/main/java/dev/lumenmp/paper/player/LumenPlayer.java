package dev.lumenmp.paper.player;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.LumenEngine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface LumenPlayer {

    static LumenPlayer player(final Player player) {
        return LumenEngine.get().player(player);
    }

    @Nullable Player player();

    void sendMessage(TranslationKey key, ComponentLike... args);

    Component render(TranslationKey key, ComponentLike... args);

    Component render(TranslatableComponent component);

    List<Component> renderList(TranslationKey key, ComponentLike... args);
}
