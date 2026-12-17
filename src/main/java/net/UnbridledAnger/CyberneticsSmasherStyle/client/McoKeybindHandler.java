package net.UnbridledAnger.CyberneticsSmasherStyle.client;

import net.UnbridledAnger.CyberneticsSmasherStyle.SmasherStyle;
import net.UnbridledAnger.CyberneticsSmasherStyle.network.payload.OpenMentalComputationalOffloaderPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = SmasherStyle.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class McoKeybindHandler {
    private McoKeybindHandler() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        while (McoKeyMappings.OPEN_MCO.consumeClick()) {
            if (minecraft.screen != null) continue;
            PacketDistributor.sendToServer(new OpenMentalComputationalOffloaderPayload());
        }
    }
}
