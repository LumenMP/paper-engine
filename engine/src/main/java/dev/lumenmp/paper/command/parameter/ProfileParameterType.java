package dev.lumenmp.paper.command.parameter;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.paper.api.TranslationKeys;
import dev.lumenmp.paper.api.command.exception.TranslatableCommandException;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;
import revxrsal.commands.parameter.ParameterType;
import revxrsal.commands.stream.MutableStringStream;

import static net.kyori.adventure.text.Component.text;

public final class ProfileParameterType implements ParameterType<BukkitCommandActor, Profile> {

    private final Server server;
    private final LumenClient client;

    public ProfileParameterType(final Server server, final LumenClient client) {
        this.server = server;
        this.client = client;
    }

    @Override
    public Profile parse(
            final @NonNull MutableStringStream input, final @NonNull ExecutionContext<BukkitCommandActor> context) {
        final String name = input.readString();
        return this.client
                .profileService()
                .findProfileByName(name)
                .orElseThrow(() -> new TranslatableCommandException(
                        TranslationKeys.commandKey(context.command()).append("invalid_profile"), text(name)));
    }

    @Override
    public @NonNull SuggestionProvider<BukkitCommandActor> defaultSuggestions() {
        return context ->
                this.server.getOnlinePlayers().stream().map(Player::getName).toList();
    }
}
