package net.UnbridledAnger.CyberneticsSmasherStyle.common.capabilities;

import com.perigrine3.createcybernetics.common.energy.ConditionalBlockPower;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.entity.AdvancedRobosurgeonBlockEntity;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.entity.ModBlockEntities;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Registers the Advanced Robosurgeon's Forge Energy capability.
 *
 * This mirrors Cybernetics' Robosurgeon capability registration.
 */
public final class ModBlockCapabilities {
    private ModBlockCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.ADVANCED_ROBOSURGEON_BLOCKENTITY.get(),
                ModBlockCapabilities::getAdvancedRobosurgeonEnergy
        );
    }

    private static net.neoforged.neoforge.energy.IEnergyStorage getAdvancedRobosurgeonEnergy(
            AdvancedRobosurgeonBlockEntity blockEntity,
            net.minecraft.core.Direction side
    ) {
        // Match Cybernetics: energy capability is exposed only when FE mode is enabled.
        if (!ConditionalBlockPower.shouldUseEnergyInsteadOfRedstone()) {
            return null;
        }

        return blockEntity.getEnergyStorage();
    }
}
