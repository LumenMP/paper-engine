package dev.lumenmp.paper.tablist;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.minimessage.tag.Tag.styling;
import static net.kyori.adventure.text.minimessage.translation.Argument.tag;

public final class BuiltinTabList implements TabListAdapter {

    private static final TranslationKey BASE_KEY = TranslationKeys.BASE_KEY.append("tab_list");

    private final LumenEngine engine;

    public BuiltinTabList(final LumenEngine engine) {
        this.engine = engine;
    }

    @Override
    public Component provideFooter(final LumenPlayer player) {
        return player.render(BASE_KEY.append("footer"));
    }

    @Override
    public Component provideHeader(final LumenPlayer lumenPlayer) {
        final Player player = lumenPlayer.player();
        final String fullServerName = this.engine.serverName();
        final String serverName = fullServerName.substring(0, fullServerName.lastIndexOf('-'));
        final String[] split = fullServerName.split("-");
        final String serverId = split[split.length - 1];

        final double tps = player.getServer().getTPS()[0];
        final int ping = player.getPing();

        return lumenPlayer.render(
                BASE_KEY.append("header"),
                text(serverName),
                text(serverId),
                text(tps > 20 ? "20*" : "%.2f".formatted(tps)),
                text(ping),
                text(this.countOnlinePlayers()),
                tag("tps_color", styling(this.tpsBasedColor(tps))),
                tag("ping_color", styling(this.pingBasedColor(ping))));
    }

    private int countOnlinePlayers() {
        final LumenClient client = this.engine.client();
        final String[] serverTypes = client.serverService().findAll().stream()
                .map(GameServer::type)
                .distinct()
                .toArray(String[]::new);
        return client.serverService().findPlayersByType(serverTypes).size();
    }

    private TextColor tpsBasedColor(final double tps) {
        if (tps > 20) {
            return NamedTextColor.AQUA;
        } else if (tps >= 16) {
            return NamedTextColor.GREEN;
        } else if (tps >= 12) {
            return NamedTextColor.YELLOW;
        } else if (tps >= 8) {
            return NamedTextColor.GOLD;
        } else {
            return NamedTextColor.RED;
        }
    }

    private TextColor pingBasedColor(final long ping) {
        if (ping < 25) {
            return NamedTextColor.AQUA;
        } else if (ping < 50) {
            return NamedTextColor.YELLOW;
        } else if (ping < 100) {
            return NamedTextColor.GOLD;
        } else {
            return NamedTextColor.RED;
        }
    }
}
