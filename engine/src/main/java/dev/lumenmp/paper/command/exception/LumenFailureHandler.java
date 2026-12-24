package dev.lumenmp.paper.command.exception;

import org.jspecify.annotations.NonNull;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.command.Potential;
import revxrsal.commands.exception.context.ErrorContext;
import revxrsal.commands.node.DispatcherSettings;
import revxrsal.commands.node.FailureHandler;
import revxrsal.commands.stream.StringStream;

import java.util.List;

public final class LumenFailureHandler implements FailureHandler<BukkitCommandActor> {

    private final FailureHandler<BukkitCommandActor> delegate =
            DispatcherSettings.<BukkitCommandActor>builder().build().failureHandler();

    @Override
    public void handleFailedAttempts(
            final @NonNull BukkitCommandActor actor,
            final @NonNull List<Potential<BukkitCommandActor>> failedAttempts,
            final @NonNull StringStream input) {
        final List<Potential<BukkitCommandActor>> invalidArguments = failedAttempts.stream()
                .filter(attempt -> attempt.errorContext() instanceof ErrorContext.ParsingParameter<?>)
                .toList();
        this.delegate.handleFailedAttempts(
                actor, invalidArguments.isEmpty() ? failedAttempts : invalidArguments, input);
    }
}
