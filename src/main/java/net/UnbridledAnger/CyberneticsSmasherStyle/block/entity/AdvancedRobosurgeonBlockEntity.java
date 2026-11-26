package net.UnbridledAnger.CyberneticsSmasherStyle.block.entity;

import com.perigrine3.createcybernetics.api.CyberwareSlot;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.entity.ModBlockEntities;
import com.perigrine3.createcybernetics.common.energy.ConditionalBlockPower;
import com.perigrine3.createcybernetics.common.energy.ExternalEnergyInputTracker;
import com.perigrine3.createcybernetics.common.energy.SyncingEnergyStorage;
import com.perigrine3.createcybernetics.common.surgery.DefaultOrgans;
import net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.surgery.advancedrobosurgeon.AdvancedRobosurgeonMenu;
import net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.surgery.advancedrobosurgeon.AdvancedRobosurgeonSlotLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class AdvancedRobosurgeonBlockEntity extends BlockEntity implements MenuProvider, ExternalEnergyInputTracker {
    public final ItemStackHandler inventory =
            new ItemStackHandler(AdvancedRobosurgeonSlotLayout.TOTAL_SLOTS) {

        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);

            ItemStack stack = getStackInSlot(slot);

            if (stack.isEmpty()) {
                staged[slot] = false;
                markedForRemoval[slot] = false;

                setChanged();
                updateComparatorOutput();
                return;
            }

            if (surgeryInProgress) {
                setChanged();
                updateComparatorOutput();
                return;
            }

            if (!installed[slot]) {
                staged[slot] = true;
                markedForRemoval[slot] = false;
            }

            setChanged();
            updateComparatorOutput();

            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(
                        getBlockPos(),
                        getBlockState(),
                        getBlockState(),
                        3
                );
            }
        }
    };

    private static final String TAG_ENERGY = "Energy";
    private static final int ENERGY_PULL_PER_TICK = 4_000;

    private final SyncingEnergyStorage energyStorage = new SyncingEnergyStorage(
            this,
            250_000,
            4_000,
            4_000
    );

    private boolean surgeryInProgress = false;

    public final boolean[] installed =
            new boolean[AdvancedRobosurgeonSlotLayout.TOTAL_SLOTS];

    public final boolean[] staged =
            new boolean[AdvancedRobosurgeonSlotLayout.TOTAL_SLOTS];

    public final boolean[] markedForRemoval =
            new boolean[AdvancedRobosurgeonSlotLayout.TOTAL_SLOTS];

    public AdvancedRobosurgeonBlockEntity(BlockPos pos, BlockState blockState) {
        super(
                ModBlockEntities.ADVANCED_ROBOSURGEON_BLOCKENTITY.get(),
                pos,
                blockState
        );
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public SyncingEnergyStorage getMutableEnergyStorage() {
        return energyStorage;
    }

    @Override
    public void markExternalEnergyInput() {
        setChanged();
    }

    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            AdvancedRobosurgeonBlockEntity blockEntity
    ) {
        if (level.isClientSide) {
            return;
        }

        if (!ConditionalBlockPower.shouldUseEnergyInsteadOfRedstone()) {
            return;
        }

        blockEntity.pullEnergyFromNeighbors();
    }

    private void pullEnergyFromNeighbors() {
        if (level == null || level.isClientSide) {
            return;
        }

        int remainingCapacity =
                energyStorage.getMaxEnergyStored()
                        - energyStorage.getEnergyStored();

        int remainingInput = Math.min(
                ENERGY_PULL_PER_TICK,
                remainingCapacity
        );

        if (remainingInput <= 0) {
            return;
        }

        for (Direction direction : Direction.values()) {
            if (remainingInput <= 0) {
                return;
            }

            BlockPos neighborPos = worldPosition.relative(direction);

            IEnergyStorage sidedNeighborEnergy = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK,
                    neighborPos,
                    direction.getOpposite()
            );

            int receivedFromSided = pullEnergyFromHandler(
                    sidedNeighborEnergy,
                    remainingInput
            );

            remainingInput -= receivedFromSided;

            if (remainingInput <= 0) {
                return;
            }

            IEnergyStorage unsidedNeighborEnergy = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK,
                    neighborPos,
                    null
            );

            if (unsidedNeighborEnergy == sidedNeighborEnergy) {
                continue;
            }

            int receivedFromUnsided = pullEnergyFromHandler(
                    unsidedNeighborEnergy,
                    remainingInput
            );

            remainingInput -= receivedFromUnsided;
        }
    }

    private int pullEnergyFromHandler(
            IEnergyStorage neighborEnergy,
            int maxAmount
    ) {
        if (neighborEnergy == null) {
            return 0;
        }

        if (maxAmount <= 0) {
            return 0;
        }

        if (!neighborEnergy.canExtract()) {
            return 0;
        }

        if (!energyStorage.canReceive()) {
            return 0;
        }

        int simulatedExtract = neighborEnergy.extractEnergy(
                maxAmount,
                true
        );

        if (simulatedExtract <= 0) {
            return 0;
        }

        int simulatedReceive = energyStorage.receiveEnergy(
                simulatedExtract,
                true
        );

        if (simulatedReceive <= 0) {
            return 0;
        }

        int extracted = neighborEnergy.extractEnergy(
                simulatedReceive,
                false
        );

        if (extracted <= 0) {
            return 0;
        }

        int received = energyStorage.receiveEnergy(
                extracted,
                false
        );

        if (received < extracted && neighborEnergy.canReceive()) {
            neighborEnergy.receiveEnergy(
                    extracted - received,
                    false
            );
        }

        return received;
    }

    public boolean isInstalled(int index) {
        return index >= 0
                && index < installed.length
                && installed[index];
    }

    public boolean isStaged(int index) {
        return index >= 0
                && index < staged.length
                && staged[index];
    }

    public boolean isMarkedForRemoval(int index) {
        return index >= 0
                && index < markedForRemoval.length
                && markedForRemoval[index];
    }

    public void setInstalled(int index, boolean value) {
        if (index < 0 || index >= installed.length) {
            return;
        }

        installed[index] = value;

        if (!value) {
            markedForRemoval[index] = false;
        }

        setChanged();
        updateComparatorOutput();
    }

    public void setStaged(int index, boolean value) {
        if (index < 0 || index >= staged.length) {
            return;
        }

        staged[index] = value;

        if (!value) {
            markedForRemoval[index] = false;
        }

        setChanged();
        updateComparatorOutput();
    }

    public void toggleMarkedForRemoval(int index) {
        if (index < 0 || index >= markedForRemoval.length) {
            return;
        }

        if (!installed[index]) {
            return;
        }

        markedForRemoval[index] = !markedForRemoval[index];

        setChanged();
        updateComparatorOutput();
    }

    public void clearSlotStates() {
        for (int index = 0; index < inventory.getSlots(); index++) {
            staged[index] = false;
            markedForRemoval[index] = false;
        }

        setChanged();
        updateComparatorOutput();
    }

    public void beginSurgery() {
        surgeryInProgress = true;
        setChanged();
    }

    public void endSurgery() {
        surgeryInProgress = false;
        setChanged();
    }

    public void clearContents() {
        for (int index = 0; index < inventory.getSlots(); index++) {
            inventory.setStackInSlot(
                    index,
                    ItemStack.EMPTY
            );
        }
    }

    public void drops() {
        if (level == null || level.isClientSide) {
            return;
        }

        for (int index = 0; index < inventory.getSlots(); index++) {
            if (!staged[index]) {
                continue;
            }

            ItemStack stack = inventory.getStackInSlot(index);

            if (stack.isEmpty()) {
                continue;
            }

            Containers.dropItemStack(
                    level,
                    worldPosition.getX(),
                    worldPosition.getY(),
                    worldPosition.getZ(),
                    stack
            );

            inventory.setStackInSlot(
                    index,
                    ItemStack.EMPTY
            );

            staged[index] = false;
        }

        setChanged();
        updateComparatorOutput();
    }

    public int getComparatorOutput() {
        return Math.min(
                15,
                countNonDefaultImplants()
        );
    }

    private int countNonDefaultImplants() {
        int count = 0;

        for (CyberwareSlot slot : CyberwareSlot.values()) {
            int mappedSize = slot.size;

            for (int slotIndex = 0; slotIndex < mappedSize; slotIndex++) {
                int inventoryIndex =
                        AdvancedRobosurgeonSlotLayout.toInventoryIndex(slot, slotIndex);

                if (inventoryIndex < 0
                        || inventoryIndex >= inventory.getSlots()) {
                    continue;
                }

                ItemStack stack =
                        inventory.getStackInSlot(inventoryIndex);

                if (stack.isEmpty()) {
                    continue;
                }

                ItemStack defaultStack =
                        DefaultOrgans.get(slot, slotIndex);

                if (defaultStack == null || defaultStack.isEmpty()) {
                    count++;
                    continue;
                }

                if (!ItemStack.isSameItemSameComponents(
                        stack,
                        defaultStack
                )) {
                    count++;
                }
            }
        }

        return count;
    }

    private void updateComparatorOutput() {
        if (level == null || level.isClientSide) {
            return;
        }

        level.updateNeighbourForOutputSignal(
                worldPosition,
                getBlockState().getBlock()
        );
    }

    private static byte[] encode(boolean[] data) {
        byte[] encoded = new byte[data.length];

        for (int index = 0; index < data.length; index++) {
            encoded[index] = (byte) (data[index] ? 1 : 0);
        }

        return encoded;
    }


    private static void decode(byte[] encoded, boolean[] target) {
        java.util.Arrays.fill(target, false);

        if (encoded.length == 65) {
            int oldBase = 0;

            for (CyberwareSlot slot : CyberwareSlot.values()) {
                int count = AdvancedRobosurgeonSlotLayout.getLegacyCount(slot);

                for (int i = 0; i < count; i++) {
                    int newIndex =
                            AdvancedRobosurgeonSlotLayout.toInventoryIndex(slot, i);

                    if (oldBase + i < encoded.length && newIndex >= 0) {
                        target[newIndex] = encoded[oldBase + i] != 0;
                    }
                }

                oldBase += count;
            }

            return;
        }

        int length = Math.min(encoded.length, target.length);

        for (int i = 0; i < length; i++) {
            target[i] = encoded[i] != 0;
        }
    }


    @Override
    protected void saveAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {
        super.saveAdditional(tag, registries);

        tag.put(
                "inventory",
                inventory.serializeNBT(registries)
        );

        tag.putByteArray(
                "Installed",
                encode(installed)
        );

        tag.putByteArray(
                "Staged",
                encode(staged)
        );

        tag.putByteArray(
                "Marked",
                encode(markedForRemoval)
        );

        tag.putInt(
                TAG_ENERGY,
                energyStorage.getEnergyStored()
        );
    }

    @Override
    protected void loadAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {
        super.loadAdditional(tag, registries);

        if (tag.contains("inventory")) {
            CompoundTag inventoryTag = tag.getCompound("inventory");

            int savedSize = inventoryTag.contains("Size")
                    ? inventoryTag.getInt("Size")
                    : 65;

            if (savedSize == 65) {
                ItemStackHandler oldInventory = new ItemStackHandler(65);
                oldInventory.deserializeNBT(registries, inventoryTag);

                for (CyberwareSlot slot : CyberwareSlot.values()) {
                    int count = AdvancedRobosurgeonSlotLayout.getLegacyCount(slot);

                    for (int i = 0; i < count; i++) {
                        int oldIndex =
                                AdvancedRobosurgeonSlotLayout.getLegacyIndex(slot, i);

                        int newIndex =
                                AdvancedRobosurgeonSlotLayout.toInventoryIndex(slot, i);

                        inventory.setStackInSlot(
                                newIndex,
                                oldInventory.getStackInSlot(oldIndex).copy()
                        );
                    }
                }
            } else {
                inventory.deserializeNBT(registries, inventoryTag);
            }
        }

        if (tag.contains("Installed")) {
            decode(
                    tag.getByteArray("Installed"),
                    installed
            );
        }

        if (tag.contains("Staged")) {
            decode(
                    tag.getByteArray("Staged"),
                    staged
            );
        }

        if (tag.contains("Marked")) {
            decode(
                    tag.getByteArray("Marked"),
                    markedForRemoval
            );
        }

        if (tag.contains(TAG_ENERGY)) {
            energyStorage.setEnergyStoredSilently(
                    tag.getInt(TAG_ENERGY)
            );
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(
            HolderLookup.Provider registries
    ) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(
                "gui.advancedrobosurgeon.title"
        );
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(
            int containerId,
            Inventory inventory,
            Player player
    ) {
        return new AdvancedRobosurgeonMenu(
                containerId,
                inventory,
                this
        );
    }

    public AbstractContainerMenu getMenu(
            int containerId,
            Inventory inventory,
            Player player
    ) {
        return new AdvancedRobosurgeonMenu(
                containerId,
                inventory,
                this
        );
    }
}