package net.UnbridledAnger.CyberneticsSmasherStyle.network;

import net.UnbridledAnger.CyberneticsSmasherStyle.SmasherStyle;
import net.UnbridledAnger.CyberneticsSmasherStyle.network.handler.OpenMentalComputationalOffloaderHandler;
import net.UnbridledAnger.CyberneticsSmasherStyle.network.payload.OpenMentalComputationalOffloaderPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = SmasherStyle.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetworking {
    private ModNetworking() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar(SmasherStyle.MODID).versioned("1").playToServer(
                OpenMentalComputationalOffloaderPayload.TYPE,
                OpenMentalComputationalOffloaderPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        OpenMentalComputationalOffloaderHandler.handle(player);
                    }
                })
        );
    }
}
