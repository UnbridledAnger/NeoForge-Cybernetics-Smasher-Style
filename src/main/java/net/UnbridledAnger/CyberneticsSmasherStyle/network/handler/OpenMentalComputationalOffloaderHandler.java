package net.UnbridledAnger.CyberneticsSmasherStyle.network.handler;

import net.UnbridledAnger.CyberneticsSmasherStyle.common.MentalComputationalOffloaderHandler;
import net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.mentalcomputationaloffloader.MentalComputationalOffloaderMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

public final class OpenMentalComputationalOffloaderHandler {
    private OpenMentalComputationalOffloaderHandler() {}

    public static void handle(ServerPlayer player) {
        if (player == null || !com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.usesDataIntegrity(player)
                || MentalComputationalOffloaderHandler.findInstalledImplant(player).isEmpty()) return;
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, ignored) -> new MentalComputationalOffloaderMenu(containerId, inventory),
                Component.translatable("gui.smasherstyle.mental_computational_offloader.title")
        ));
    }
}
