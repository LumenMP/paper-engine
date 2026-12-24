package dev.lumenmp.paper.command.sender;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.paper.player.LumenPlayer;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.command.CommandParameter;
import revxrsal.commands.command.ExecutableCommand;
import revxrsal.commands.process.SenderResolver;

public final class LumenPlayerSenderResolver implements SenderResolver<BukkitCommandActor> {

    private final LumenClient client;

    public LumenPlayerSenderResolver(final LumenClient client) {
        this.client = client;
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
        return new LumenPlayer(actor.requirePlayer(), this.client);
    }
}
