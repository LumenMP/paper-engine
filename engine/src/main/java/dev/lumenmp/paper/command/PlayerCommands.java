package dev.lumenmp.paper.command;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.paper.menu.profile.ProfileMenu;
import dev.lumenmp.paper.player.LumenPlayer;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Optional;

public final class PlayerCommands {

    private final LumenClient client;

    public PlayerCommands(final LumenClient client) {
        this.client = client;
    }

    @Command({"profile", "profil"})
    public void openProfile(final LumenPlayer sender, @Optional final Profile target) {
        final Profile profile = target == null
                ? this.client
                        .profileService()
                        .findProfileById(sender.player().getUniqueId())
                        .orElseThrow()
                : target;
        final RankType rankType = this.client.rankService().findPrimaryRankTypeByOwner(profile.id());
        new ProfileMenu(sender, profile, rankType).open();
    }
}
