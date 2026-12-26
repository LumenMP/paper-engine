package dev.lumenmp.paper.chat;

import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import io.papermc.paper.chat.ChatRenderer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentIteratorType;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import static net.kyori.adventure.text.Component.*;

@NullMarked
public final class RankChatRenderer implements ChatRenderer {

    private final LumenPlayerHolder playerHolder;
    private final @Nullable RankType rankType;

    public RankChatRenderer(final LumenPlayerHolder playerHolder, final @Nullable RankType rankType) {
        this.playerHolder = playerHolder;
        this.rankType = rankType;
    }

    @Override
    public Component render(
            final Player source, final Component sourceDisplayName, final Component message, final Audience viewer) {
        return textOfChildren(
                this.author(sourceDisplayName, viewer),
                text(": ", NamedTextColor.DARK_GRAY),
                message.color(this.rankType == null ? NamedTextColor.GRAY : NamedTextColor.WHITE));
    }

    private Component author(final Component displayName, final Audience viewer) {
        if (this.rankType == null) {
            return displayName.color(NamedTextColor.GRAY);
        }
        final Component rank = this.rank(this.rankType, viewer);
        return textOfChildren(rank, space(), displayName.color(firstColor(rank)));
    }

    private static @Nullable TextColor firstColor(final Component component) {
        for (final Component part : component.iterable(ComponentIteratorType.DEPTH_FIRST)) {
            if (part.color() != null) {
                return part.color();
            }
        }
        return null;
    }

    private Component rank(final RankType rankType, final Audience viewer) {
        final TranslatableComponent rank = translatable(rankType.displayKey());
        if (!(viewer instanceof final Player player)) {
            return rank;
        }
        try {
            return this.playerHolder.player(player).render(rank);
        } catch (final LumenException _) {
            return rank;
        }
    }
}
