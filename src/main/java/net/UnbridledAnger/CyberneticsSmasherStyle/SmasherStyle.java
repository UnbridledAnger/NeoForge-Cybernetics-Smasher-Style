package net.UnbridledAnger.CyberneticsSmasherStyle;

import net.UnbridledAnger.CyberneticsSmasherStyle.item.ModItems;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.ModBlocks;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.entity.ModBlockEntities;
import net.UnbridledAnger.CyberneticsSmasherStyle.common.capabilities.ModBlockCapabilities;
import net.UnbridledAnger.CyberneticsSmasherStyle.screen.ModMenuTypes;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.fml.event.config.ModConfigEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(SmasherStyle.MODID)
public class SmasherStyle {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "smasherstyle";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public SmasherStyle(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);
        modEventBus.addListener(this::onConfigLoading);
        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);

        // Register the Advanced Robosurgeon's FE block capability.
        modEventBus.addListener(ModBlockCapabilities::register);


        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us

    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.netherite_leg);
            event.accept(ModItems.MENTAL_COMPUTATIONAL_OFFLOADER);
            event.accept(ModBlocks.ADVANCEDROBOSURGEON);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }
    private void onConfigLoading(ModConfigEvent.Loading event) {
        ModConfig config = event.getConfig();

        if (!config.getModId().equals(MODID)) {
            return;
        }

        if (config.getType() != ModConfig.Type.SERVER) {
            return;
        }

        SlotOverwrite.apply();
    }
}
