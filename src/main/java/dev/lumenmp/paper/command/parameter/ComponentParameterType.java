package dev.lumenmp.paper.command.parameter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;
import revxrsal.commands.parameter.ParameterType;
import revxrsal.commands.stream.MutableStringStream;

public final class ComponentParameterType implements ParameterType<BukkitCommandActor, Component> {

    @Override
    public Component parse(
            final @NonNull MutableStringStream input, final @NonNull ExecutionContext<BukkitCommandActor> context) {
        return MiniMessage.miniMessage().deserialize(input.consumeRemaining());
    }

    @Override
    public boolean isGreedy() {
        return true;
    }
}
