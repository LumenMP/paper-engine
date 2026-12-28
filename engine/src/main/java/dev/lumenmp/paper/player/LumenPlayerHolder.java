package dev.lumenmp.paper.player;

import dev.lumenmp.client.LumenClient;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LumenPlayerHolder {

    private final Map<UUID, LumenPlayer> holder = new ConcurrentHashMap<>();
    private final LumenClient client;

    public LumenPlayerHolder(final LumenClient client) {
        this.client = client;
    }

    public LumenPlayer player(final Player player) {
        return this.holder.computeIfAbsent(player.getUniqueId(), uuid -> new LumenPlayerImpl(uuid, this.client));
    }

    public void remove(final Player player) {
        this.holder.remove(player.getUniqueId());
    }
}
