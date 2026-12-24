package dev.lumenmp.paper.command.exception;

import dev.lumenmp.paper.api.command.exception.TranslatableCommandException;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import net.kyori.adventure.text.Component;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.bukkit.exception.BukkitExceptionHandler;

public final class LumenExceptionHandler extends BukkitExceptionHandler {

    private final LumenPlayerHolder playerHolder;

    public LumenExceptionHandler(final LumenPlayerHolder playerHolder) {
        this.playerHolder = playerHolder;
    }

    @HandleException
    public void onTranslatable(final TranslatableCommandException e, final BukkitCommandActor actor) {
        if (actor.isPlayer()) {
            this.playerHolder.player(actor.requirePlayer()).sendMessage(e.key(), e.args());
            return;
        }

        actor.sender().sendMessage(Component.translatable(e.key().key()).arguments(e.args()));
    }
}
