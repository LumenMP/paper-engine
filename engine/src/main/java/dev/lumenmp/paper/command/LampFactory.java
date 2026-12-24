package dev.lumenmp.paper.command;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.paper.api.command.annotation.RequiredWeight;
import dev.lumenmp.paper.command.exception.LumenExceptionHandler;
import dev.lumenmp.paper.command.exception.LumenFailureHandler;
import dev.lumenmp.paper.command.parameter.ComponentParameterType;
import dev.lumenmp.paper.command.parameter.ProfileParameterType;
import dev.lumenmp.paper.command.parameter.RankTypeParameterType;
import dev.lumenmp.paper.command.permission.RankWeightResolver;
import dev.lumenmp.paper.command.sender.LumenPlayerSenderResolver;
import dev.lumenmp.paper.player.LumenPlayerHolder;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.BukkitLamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public final class LampFactory {

    private LampFactory() {}

    public static Lamp.Builder<BukkitCommandActor> builder(
            final JavaPlugin plugin, final LumenClient client, final LumenPlayerHolder playerHolder) {
        final var weightResolver = new RankWeightResolver(client);
        return BukkitLamp.builder(plugin)
                .senderResolver(new LumenPlayerSenderResolver(playerHolder))
                .permissionForAnnotation(
                        RequiredWeight.class,
                        requiredWeight -> actor -> !actor.isPlayer()
                                || weightResolver.hasWeight(actor.requirePlayer(), requiredWeight.value()))
                .parameterTypes(types -> types.addParameterType(RankType.class, new RankTypeParameterType(client))
                        .addParameterType(Profile.class, new ProfileParameterType(plugin.getServer(), client))
                        .addParameterType(Component.class, new ComponentParameterType()))
                .dispatcherSettings(
                        settings -> settings.rejectTrailingInput(true).failureHandler(new LumenFailureHandler()))
                .exceptionHandler(new LumenExceptionHandler(playerHolder));
    }
}
