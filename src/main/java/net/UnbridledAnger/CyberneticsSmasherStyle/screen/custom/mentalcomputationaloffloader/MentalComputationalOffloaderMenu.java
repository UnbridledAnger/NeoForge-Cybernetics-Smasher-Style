package net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.mentalcomputationaloffloader;

import net.UnbridledAnger.CyberneticsSmasherStyle.common.MentalComputationalOffloaderHandler;
import net.UnbridledAnger.CyberneticsSmasherStyle.screen.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class MentalComputationalOffloaderMenu extends AbstractContainerMenu {
    public static final int ENERGY_SLOT_X = 84;
    public static final int ENERGY_SLOT_Y = 39;
    private final Player player;
    private final Container energyContainer;

    public MentalComputationalOffloaderMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory);
    }

    public MentalComputationalOffloaderMenu(int containerId, Inventory inventory) {
        super(ModMenuTypes.MENTAL_COMPUTATIONAL_OFFLOADER_MENU.get(), containerId);
        this.player = inventory.player;
        this.energyContainer = new EnergyItemContainer(player);

        addSlot(new Slot(energyContainer, 0, ENERGY_SLOT_X, ENERGY_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                if (stack.isEmpty()) return false;
                var energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
                return energy != null && energy.canExtract();
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, 9 + row * 9 + col, 12 + col * 18, 81 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 12 + col * 18, 139));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player == this.player
                && com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.usesDataIntegrity(player)
                && !MentalComputationalOffloaderHandler.findInstalledImplant(player).isEmpty();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index == 0) {
            if (!moveItemStackTo(source, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(source, 0, 1, false)) return ItemStack.EMPTY;
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    private static final class EnergyItemContainer implements Container {
        private final Player player;
        private EnergyItemContainer(Player player) { this.player = player; }
        private ItemStack implant() { return MentalComputationalOffloaderHandler.findInstalledImplant(player); }
        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return getItem(0).isEmpty(); }
        @Override public ItemStack getItem(int slot) {
            return slot == 0 ? MentalComputationalOffloaderHandler.getEnergyItem(implant(), player) : ItemStack.EMPTY;
        }
        @Override public ItemStack removeItem(int slot, int amount) {
            if (slot != 0 || amount <= 0) return ItemStack.EMPTY;
            ItemStack current = getItem(0);
            if (current.isEmpty()) return ItemStack.EMPTY;
            ItemStack removed = current.split(amount);
            MentalComputationalOffloaderHandler.setEnergyItem(implant(), current, player);
            return removed;
        }
        @Override public ItemStack removeItemNoUpdate(int slot) {
            if (slot != 0) return ItemStack.EMPTY;
            ItemStack current = getItem(0);
            MentalComputationalOffloaderHandler.setEnergyItem(implant(), ItemStack.EMPTY, player);
            return current;
        }
        @Override public void setItem(int slot, ItemStack stack) {
            if (slot != 0) return;
            MentalComputationalOffloaderHandler.setEnergyItem(implant(), stack, player);
        }
        @Override public void setChanged() {}
        @Override public boolean stillValid(Player player) { return player == this.player; }
        @Override public void clearContent() { MentalComputationalOffloaderHandler.setEnergyItem(implant(), ItemStack.EMPTY, player); }
    }
}
