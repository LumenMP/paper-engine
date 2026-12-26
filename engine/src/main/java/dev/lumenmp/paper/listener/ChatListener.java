package dev.lumenmp.paper.listener;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.paper.chat.RankChatRenderer;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.Optional;
import java.util.logging.Logger;

public final class ChatListener implements Listener {

    private final Logger logger;
    private final LumenClient client;
    private final LumenPlayerHolder playerHolder;

    public ChatListener(final Logger logger, final LumenClient client, final LumenPlayerHolder playerHolder) {
        this.logger = logger;
        this.client = client;
        this.playerHolder = playerHolder;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(final AsyncChatEvent event) {
        event.renderer(new RankChatRenderer(this.playerHolder, this.findVisibleRankType(event.getPlayer())));
    }

    private @Nullable RankType findVisibleRankType(final Player player) {
        try {
            return this.client.rankService().findActiveRanksByOwner(player.getUniqueId()).stream()
                    .map(rank -> this.client.rankTypeService().findRankTypeById(rank.rankType()))
                    .flatMap(Optional::stream)
                    .filter(RankType::visible)
                    .max(Comparator.comparingInt(RankType::weight))
                    .orElse(null);
        } catch (final LumenException exception) {
            this.logger.warning("Could not find the rank of " + player.getName() + ": " + exception.getMessage());
            return null;
        }
    }
}
