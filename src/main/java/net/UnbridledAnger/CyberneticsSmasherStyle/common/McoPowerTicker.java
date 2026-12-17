package net.UnbridledAnger.CyberneticsSmasherStyle.common;

import net.UnbridledAnger.CyberneticsSmasherStyle.SmasherStyle;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = SmasherStyle.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class McoPowerTicker {
    private McoPowerTicker() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        var implant = MentalComputationalOffloaderHandler.findInstalledImplant(player);
        if (!implant.isEmpty()) MentalComputationalOffloaderHandler.tick(player, implant);
    }
}
