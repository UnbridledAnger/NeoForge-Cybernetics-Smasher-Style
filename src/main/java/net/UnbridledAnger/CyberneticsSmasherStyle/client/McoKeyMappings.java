package net.UnbridledAnger.CyberneticsSmasherStyle.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.UnbridledAnger.CyberneticsSmasherStyle.SmasherStyle;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = SmasherStyle.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class McoKeyMappings {
    public static final KeyMapping OPEN_MCO = new KeyMapping(
            "key.smasherstyle.mental_computational_offloader",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.createcybernetics"
    );

    private McoKeyMappings() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MCO);
    }
}
