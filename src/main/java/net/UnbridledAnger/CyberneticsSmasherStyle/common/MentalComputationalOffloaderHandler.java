package net.UnbridledAnger.CyberneticsSmasherStyle.common;

import net.UnbridledAnger.CyberneticsSmasherStyle.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class MentalComputationalOffloaderHandler {
    public static final String ENERGY_ITEM_TAG = "MentalComputationalOffloaderEnergyItem";
    private static final String ACTIVE_TAG = "MentalComputationalOffloaderActive";

    private MentalComputationalOffloaderHandler() {}

    public static int getConfiguredBonus() {
        return Math.max(0, Config.MCO_DATA_INTEGRITY_BONUS.get());
    }

    public static int getConfiguredEnergyUse() {
        return Math.max(1, Config.MCO_ENERGY_PER_TICK.get());
    }

    public static int getMaxIntegrity(Player player) {
        int base = com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.getMaxIntegrity();
        return base + (isPowered(player) ? getConfiguredBonus() : 0);
    }

    public static boolean isPowered(Player player) {
        if (player == null || !com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.usesDataIntegrity(player)) return false;
        ItemStack implant = findInstalledImplant(player);
        if (implant.isEmpty()) return false;
        return implant.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getBoolean(ACTIVE_TAG);
    }

    public static void tick(Player player, ItemStack implant) {
        if (player.level().isClientSide) return;
        if (!com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.usesDataIntegrity(player)) {
            setActive(implant, false, player);
            clampIntegrityToBase(player);
            return;
        }
        ItemStack energyItem = getEnergyItem(implant, player);
        boolean powered = false;
        if (!energyItem.isEmpty()) {
            IEnergyStorage energy = energyItem.getCapability(Capabilities.EnergyStorage.ITEM);
            int cost = getConfiguredEnergyUse();
            if (energy != null && energy.canExtract() && energy.getEnergyStored() >= cost
                    && energy.extractEnergy(cost, true) >= cost
                    && energy.extractEnergy(cost, false) >= cost) {
                powered = true;
                setEnergyItem(implant, energyItem, player);
            }
        }
        boolean wasPowered = implant.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getBoolean(ACTIVE_TAG);

        if (wasPowered != powered) {
            adjustCurrentIntegrityForPowerTransition(player, wasPowered, powered);
        }

        setActive(implant, powered, player);
        if (!powered) clampIntegrityToBase(player);
    }

    public static void onInstalled(Player player) {
        ItemStack implant = findInstalledImplant(player);
        if (!implant.isEmpty()) setActive(implant, false, player);
        clampIntegrityToBase(player);
    }

    public static void removeBonus(Player player) {
        ItemStack implant = findInstalledImplant(player);
        if (!implant.isEmpty()) setActive(implant, false, player);
        clampIntegrityToBase(player);
    }

    /**
     * Keep the player's percentage intact when the Offloader's temporary capacity
     * is added or removed. Without this, activating the implant raises the
     * denominator while leaving the current value unchanged, which can make a
     * full-integrity player appear severely degraded.
     */
    private static void adjustCurrentIntegrityForPowerTransition(Player player, boolean wasPowered, boolean powered) {
        if (player == null || !player.hasData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE)) return;
        var data = player.getData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE);
        if (data == null) return;

        int base = com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.getMaxIntegrity();
        int expanded = base + getConfiguredBonus();
        if (base <= 0 || expanded <= 0) return;

        double current = data.getDataIntegrityPrecise();
        double adjusted = powered
                ? current * (expanded / (double) base)
                : current * (base / (double) expanded);
        data.setDataIntegrityPrecise(Math.min(powered ? expanded : base, adjusted));
        data.setDirty();

        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            com.perigrine3.createcybernetics.common.capabilities.ModAttachments.syncCyberware(serverPlayer);
        }
    }

    private static void clampIntegrityToBase(Player player) {
        if (player == null || !player.hasData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE)) return;
        var data = player.getData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE);
        if (data != null) {
            int base = com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.getMaxIntegrity();
            if (data.getDataIntegrityPrecise() > base) data.setDataIntegrityPrecise(base);
        }
    }

    private static void setActive(ItemStack implant, boolean active, Player player) {
        CompoundTag tag = implant.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.getBoolean(ACTIVE_TAG) == active && tag.contains(ACTIVE_TAG)) return;
        tag.putBoolean(ACTIVE_TAG, active);
        implant.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        markCyberwareDirty(player, false);
    }

    public static ItemStack findInstalledImplant(Player player) {
        if (player == null || !player.hasData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE)) {
            return ItemStack.EMPTY;
        }
        var data = player.getData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE);
        var brains = data.getAll().get(com.perigrine3.createcybernetics.api.CyberwareSlot.BRAIN);
        if (brains == null) return ItemStack.EMPTY;
        for (var installed : brains) {
            if (installed == null || installed.getItem() == null || installed.getItem().isEmpty()) continue;
            if (installed.getItem().getItem() instanceof net.UnbridledAnger.CyberneticsSmasherStyle.item.MentalComputationalOffloaderItem) {
                return installed.getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack getEnergyItem(ItemStack implant, Player player) {
        if (implant == null || implant.isEmpty()) return ItemStack.EMPTY;
        CustomData customData = implant.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (!tag.contains(ENERGY_ITEM_TAG, CompoundTag.TAG_COMPOUND)) return ItemStack.EMPTY;
        return ItemStack.parseOptional(player.registryAccess(), tag.getCompound(ENERGY_ITEM_TAG));
    }

    public static void setEnergyItem(ItemStack implant, ItemStack energyItem, Player player) {
        if (implant == null || implant.isEmpty()) return;
        CompoundTag tag = implant.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (energyItem == null || energyItem.isEmpty()) {
            tag.remove(ENERGY_ITEM_TAG);
        } else {
            tag.put(ENERGY_ITEM_TAG, energyItem.save(player.registryAccess()));
        }
        if (tag.isEmpty()) implant.remove(DataComponents.CUSTOM_DATA);
        else implant.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        markCyberwareDirty(player, player instanceof net.minecraft.server.level.ServerPlayer sp
                && sp.containerMenu instanceof net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.mentalcomputationaloffloader.MentalComputationalOffloaderMenu);
    }

    private static void markCyberwareDirty(Player player, boolean syncNow) {
        if (player == null || !player.hasData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE)) return;
        var data = player.getData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE);
        if (data != null) data.setDirty();
        if (syncNow && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && serverPlayer.tickCount % 20 == 0) {
            com.perigrine3.createcybernetics.common.capabilities.ModAttachments.syncCyberware(serverPlayer);
        }
    }
}
