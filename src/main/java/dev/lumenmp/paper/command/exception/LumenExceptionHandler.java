package dev.lumenmp.paper.command.exception;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.bukkit.exception.BukkitExceptionHandler;

public final class LumenExceptionHandler extends BukkitExceptionHandler {

    private final LumenClient client;

    public LumenExceptionHandler(final LumenClient client) {
        this.client = client;
    }

    @HandleException
    public void onTranslatable(final TranslatableCommandException e, final BukkitCommandActor actor) {
        if (actor.isPlayer()) {
            new LumenPlayer(actor.requirePlayer(), this.client).sendMessage(e.key(), e.args());
            return;
        }

        actor.sender().sendMessage(Component.translatable(e.key().key()).arguments(e.args()));
    }
}
