package net.UnbridledAnger.CyberneticsSmasherStyle.item;

import net.UnbridledAnger.CyberneticsSmasherStyle.SmasherStyle;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(SmasherStyle.MODID);

    public static final DeferredItem<Item> netherite_leg=ITEMS.register("netherite_leg",
            ()->new Item(new Item.Properties()));

    public static final DeferredItem<Item> MENTAL_COMPUTATIONAL_OFFLOADER = ITEMS.register(
            "mental_computational_offloader",
            () -> new MentalComputationalOffloaderItem(new Item.Properties().stacksTo(1))
    );

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}

