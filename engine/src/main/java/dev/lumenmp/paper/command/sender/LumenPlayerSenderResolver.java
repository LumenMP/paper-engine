package dev.lumenmp.paper.command.sender;

import dev.lumenmp.paper.api.player.LumenPlayer;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.command.CommandParameter;
import revxrsal.commands.command.ExecutableCommand;
import revxrsal.commands.process.SenderResolver;

public final class LumenPlayerSenderResolver implements SenderResolver<BukkitCommandActor> {

    private final LumenPlayerHolder playerHolder;

    public LumenPlayerSenderResolver(final LumenPlayerHolder playerHolder) {
        this.playerHolder = playerHolder;
    }

    @Override
    public boolean isSenderType(final @NonNull CommandParameter parameter) {
        return parameter.type() == LumenPlayer.class;
    }

    @Override
    public @NonNull Object getSender(
            final @NonNull Class<?> customSenderType,
            final @NonNull BukkitCommandActor actor,
            final @NonNull ExecutableCommand<BukkitCommandActor> command) {
        return this.playerHolder.player(actor.requirePlayer());
    }
}
