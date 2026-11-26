package net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.surgery.advancedrobosurgeon;


import com.perigrine3.createcybernetics.api.CyberwareSlot;
import com.perigrine3.createcybernetics.api.ICyberwareItem;
import com.perigrine3.createcybernetics.api.InstalledCyberware;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.ModBlocks;
import com.perigrine3.createcybernetics.block.RobosurgeonBlock;
import com.perigrine3.createcybernetics.common.capabilities.ModAttachments;
import com.perigrine3.createcybernetics.common.capabilities.PlayerCyberwareData;
import com.perigrine3.createcybernetics.common.energy.ConditionalBlockPower;
import com.perigrine3.createcybernetics.common.surgery.DefaultOrgans;
import net.UnbridledAnger.CyberneticsSmasherStyle.screen.ModMenuTypes;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.AdvancedRobosurgeonBlock;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.entity.AdvancedRobosurgeonBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.SimpleContainerData;

import java.util.ArrayList;
import java.util.List;

public class AdvancedRobosurgeonMenu extends AbstractContainerMenu {
    public final AdvancedRobosurgeonBlockEntity blockEntity;
    private final Level level;
    private final Player player;
    private final List<AdvancedRobosurgeonSlotItemHandler> advancedRobosurgeonSlots = new ArrayList<>();
    public int getTeInventoryFirstSlotIndex() {
        return TE_INVENTORY_FIRST_SLOT_INDEX;
    }
    private static final int INVENTORY_Y_OFFSET = 56;
    private final SimpleContainerData capacityData =
            new SimpleContainerData(CyberwareSlot.values().length);

    private CyberwareSlot selectedBodyPart = CyberwareSlot.BRAIN;
    private int selectedPage = 0;

    public static final int SLOTS_PER_PAGE = 30;

    public AdvancedRobosurgeonMenu(int containerId, Inventory inv, FriendlyByteBuf buf) {
        super(ModMenuTypes.ADVANCED_ROBOSURGEON_MENU.get(), containerId);

        BlockPos pos = buf.readBlockPos();
        BlockEntity be = inv.player.level().getBlockEntity(pos);

        if (!(be instanceof AdvancedRobosurgeonBlockEntity rs)) {
            throw new IllegalStateException("Invalid block entity");
        }

        this.blockEntity = rs;
        this.level = inv.player.level();
        this.player = inv.player;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
        addCapacityData();
        addAdvancedRobosurgeonSlots();
        populateFromPlayer(inv.player);
    }

    public AdvancedRobosurgeonMenu(int containerId, Inventory inv, BlockEntity blockEntity) {
        super(ModMenuTypes.ADVANCED_ROBOSURGEON_MENU.get(), containerId);
        this.blockEntity = ((AdvancedRobosurgeonBlockEntity) blockEntity);
        this.level = inv.player.level();
        this.player = inv.player;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
        addCapacityData();
        addAdvancedRobosurgeonSlots();
        populateFromPlayer(inv.player);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        if (level.isClientSide) {
            return;
        }

        boolean powered = ConditionalBlockPower.consumeRequiredPower(
                level,
                blockEntity.getBlockPos(),
                blockEntity.getMutableEnergyStorage(),
                AdvancedRobosurgeonBlock.ENERGY_USED_PER_GUI_TICK
        );

        if (!powered) {
            player.closeContainer();
        }
    }

    public boolean isInstalled(int index) {
        return blockEntity.isInstalled(index);
    }

    public boolean isStaged(int index) {
        return blockEntity.isStaged(index);
    }

    public boolean isMarkedForRemoval(int index) {
        return blockEntity.isMarkedForRemoval(index);
    }

    public void toggleMarkedForRemoval(int index) {
        blockEntity.toggleMarkedForRemoval(index);
    }

    public void setStaged(int index, boolean value) {
        blockEntity.setStaged(index, value);
    }

    public void setInstalled(int index, boolean value) {
        blockEntity.setInstalled(index, value);
    }

    private void setMarkedForRemoval(int invIndex, boolean value) {
        boolean current = isMarkedForRemoval(invIndex);
        if (current != value) {
            toggleMarkedForRemoval(invIndex);
        }
    }
    private void addCapacityData() {
        if (!level.isClientSide) {
            for (CyberwareSlot slot : CyberwareSlot.values()) {
                capacityData.set(
                        slot.ordinal(),
                        Math.min(100, slot.size)
                );
            }
        }

        addDataSlots(capacityData);
    }

    public int getCapacity(CyberwareSlot slot) {
        return Math.max(0, Math.min(100, capacityData.get(slot.ordinal())));
    }

    public CyberwareSlot getSelectedBodyPart() {
        return selectedBodyPart;
    }

    public int getSelectedPage() {
        return selectedPage;
    }

    public void selectBodyPart(CyberwareSlot slot, int page) {
        selectedBodyPart = slot;

        int pageCount = Math.max(
                1,
                (getCapacity(slot) + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE
        );

        selectedPage = Math.max(0, Math.min(page, pageCount - 1));

        updateSlotLayout();
    }
    private void updateSlotLayout() {
        int firstSlot = selectedPage * SLOTS_PER_PAGE;

        for (AdvancedRobosurgeonSlotItemHandler slot : advancedRobosurgeonSlots) {
            CyberwareSlot type = slot.getSlotType();
            int localIndex = AdvancedRobosurgeonSlotLayout.getLocalIndex(
                    slot.getSlotIndex()
            );

            int pageIndex = localIndex % SLOTS_PER_PAGE;

            boolean visible =
                    type == selectedBodyPart
                            && localIndex >= firstSlot
                            && localIndex < firstSlot + SLOTS_PER_PAGE
                            && localIndex < getCapacity(type);
            slot.setActiveFlag(visible);
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        int slotOrdinal = buttonId / 10;
        int page = buttonId % 10;

        if (slotOrdinal < 0 || slotOrdinal >= CyberwareSlot.values().length) {
            return false;
        }

        selectBodyPart(CyberwareSlot.values()[slotOrdinal], page);
        return true;
    }

    private boolean isSlotInCurrentPage(int inventoryIndex) {
        CyberwareSlot type =
                AdvancedRobosurgeonSlotLayout.getSlotType(inventoryIndex);

        if (type != selectedBodyPart) {
            return false;
        }

        int localIndex =
                AdvancedRobosurgeonSlotLayout.getLocalIndex(inventoryIndex);

        int first = selectedPage * SLOTS_PER_PAGE;
        int last = first + SLOTS_PER_PAGE;

        return localIndex >= first
                && localIndex < last
                && localIndex < getCapacity(type);
    }

    private void addAdvancedRobosurgeonSlots() {
        for (CyberwareSlot type : CyberwareSlot.values()) {
            for (int i = 0; i < 100; i++) {
                int inventoryIndex =
                        AdvancedRobosurgeonSlotLayout.toInventoryIndex(type, i);

                int pageIndex = i % SLOTS_PER_PAGE;

                int x = 42 + (pageIndex % 6) * 18;
                int y = 34 + (pageIndex / 6) * 18;

                AdvancedRobosurgeonSlotItemHandler slot =
                        new AdvancedRobosurgeonSlotItemHandler(
                                blockEntity.inventory,
                                inventoryIndex,
                                x,
                                y,
                                type
                        );

                advancedRobosurgeonSlots.add(slot);
                addSlot(slot);
            }
        }

        updateSlotLayout();
    }

    private void populateFromPlayer(Player player) {
        if (player.level().isClientSide) return;

        PlayerCyberwareData data = player.getData(ModAttachments.CYBERWARE);
        if (data == null) return;

        for (CyberwareSlot slot : CyberwareSlot.values()) {
            InstalledCyberware[] installedData = data.getAll().get(slot);
            int mappedSize = getCapacity(slot);

            for (int i = 0; i < mappedSize; i++) {
                int invIndex = AdvancedRobosurgeonSlotLayout.toInventoryIndex(slot, i);
                if (invIndex < 0 || invIndex >= blockEntity.inventory.getSlots()) continue;

                if (isStaged(invIndex)) continue;
                if (isMarkedForRemoval(invIndex)) continue;

                ItemStack stack = ItemStack.EMPTY;

                if (installedData != null && i < installedData.length && installedData[i] != null) {
                    ItemStack inst = installedData[i].getItem();
                    if (inst != null && !inst.isEmpty()) stack = inst.copy();
                }

                blockEntity.inventory.setStackInSlot(invIndex, stack);

                setInstalled(invIndex, !stack.isEmpty());
                setStaged(invIndex, false);
                setMarkedForRemoval(invIndex, false);
            }
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId < 0 || slotId >= slots.size()) {
            super.clicked(slotId, button, clickType, player);
            return;
        }

        Slot slot = slots.get(slotId);

        if (slot instanceof AdvancedRobosurgeonSlotItemHandler rsSlot) {
            int handlerIndex = rsSlot.getSlotIndex();
            if (!isSlotInCurrentPage(handlerIndex)) {
                return;
            }
            ItemStack carried = getCarried();

            if (clickType == ClickType.THROW) {
                return;
            }

            if (clickType == ClickType.QUICK_MOVE) {
                return;
            }

            if (clickType == ClickType.PICKUP && button == 1) {
                if (carried.isEmpty() && rsSlot.hasItem() && isStaged(handlerIndex)) {

                    ItemStack stagedStack = rsSlot.getItem().copy();

                    rsSlot.set(ItemStack.EMPTY);
                    setStaged(handlerIndex, false);

                    if (isMarkedForRemoval(handlerIndex)) {
                        setMarkedForRemoval(handlerIndex, false);
                    }

                    if (isInstalled(handlerIndex)) {
                        ItemStack restore = getInstalledOrDefault(player, handlerIndex);
                        rsSlot.set(restore);
                    }

                    if (!player.getInventory().add(stagedStack)) {
                        player.drop(stagedStack, false);
                    }
                    return;
                }

                return;
            }

            if (clickType == ClickType.PICKUP && button == 0) {

                if (carried.isEmpty()
                        && rsSlot.hasItem()
                        && isInstalled(handlerIndex)
                        && !isStaged(handlerIndex)) {

                    toggleMarkedForRemoval(handlerIndex);
                    return;
                }

                if (!carried.isEmpty()
                        && rsSlot.hasItem()
                        && isInstalled(handlerIndex)
                        && !isStaged(handlerIndex)
                        && rsSlot.mayPlace(carried)) {

                    ItemStack stagedOne = carried.split(1);
                    rsSlot.set(stagedOne);

                    setStaged(handlerIndex, true);
                    setMarkedForRemoval(handlerIndex, true);

                    setInstalled(handlerIndex, true);

                    return;
                }

                if (!carried.isEmpty()
                        && !rsSlot.hasItem()
                        && !isInstalled(handlerIndex)
                        && rsSlot.mayPlace(carried)) {

                    super.clicked(slotId, button, clickType, player);

                    if (rsSlot.hasItem()) {
                        setStaged(handlerIndex, true);
                    }
                    return;
                }

                return;
            }
        }

        super.clicked(slotId, button, clickType, player);
    }

    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int VANILLA_FIRST_SLOT_INDEX = 0;
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT;

    private static final int TE_INVENTORY_SLOT_COUNT =
            AdvancedRobosurgeonSlotLayout.TOTAL_SLOTS;

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }

        Slot sourceSlot = slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();
        boolean replacesOrgan = stackReplacesOrgan(sourceStack);

        if (index < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT) {

            CyberwareSlot forcedSide = null;
            if (sourceStack.is(com.perigrine3.createcybernetics.util.ModTags.Items.LEFTLEG_ITEMS)) forcedSide = CyberwareSlot.LLEG;
            else if (sourceStack.is(com.perigrine3.createcybernetics.util.ModTags.Items.RIGHTLEG_ITEMS)) forcedSide = CyberwareSlot.RLEG;
            else if (sourceStack.is(com.perigrine3.createcybernetics.util.ModTags.Items.LEFTARM_ITEMS)) forcedSide = CyberwareSlot.LARM;
            else if (sourceStack.is(com.perigrine3.createcybernetics.util.ModTags.Items.RIGHTARM_ITEMS)) forcedSide = CyberwareSlot.RARM;

            for (int pass = 0; pass < 2; pass++) {
                for (AdvancedRobosurgeonSlotItemHandler targetSlot : advancedRobosurgeonSlots) {
                    int handlerIndex = targetSlot.getSlotIndex();

                    if (!isSlotInCurrentPage(handlerIndex)) continue;

                    CyberwareSlot targetType = targetSlot.getSlotType();

                    if (forcedSide != null && targetType != forcedSide) continue;

                    if (!sideMatches(sourceStack, targetType)) continue;

                    if (!targetSlot.mayPlace(sourceStack)) continue;

                    int maxStacks = getMaxStacksPerSlotType(sourceStack, targetType);
                    int alreadyInType = countItemInSlotType(targetType, sourceStack);
                    boolean hasInType = alreadyInType > 0;

                    if (pass == 0 && hasInType) continue;

                    if (pass == 1 && hasInType && alreadyInType >= maxStacks) continue;

                    boolean installed = isInstalled(handlerIndex);
                    boolean staged = isStaged(handlerIndex);

                    if (!installed) {
                        if (targetSlot.hasItem()) continue;

                        ItemStack moved = sourceStack.split(1);
                        targetSlot.set(moved);
                        setStaged(handlerIndex, true);

                        if (sourceStack.isEmpty()) sourceSlot.set(ItemStack.EMPTY);
                        else sourceSlot.setChanged();

                        return copy;
                    }

                    if (installed) {
                        if (!targetSlot.hasItem()) continue;
                        if (staged) continue;

                        if (!replacesOrgan) continue;
                        if (!canReplaceExisting(sourceStack, targetSlot.getItem(), targetType)) continue;

                        ItemStack moved = sourceStack.split(1);
                        targetSlot.set(moved);
                        setStaged(handlerIndex, true);
                        setMarkedForRemoval(handlerIndex, true);

                        if (sourceStack.isEmpty()) sourceSlot.set(ItemStack.EMPTY);
                        else sourceSlot.setChanged();

                        return copy;
                    }
                }
            }

            return ItemStack.EMPTY;
        }

        return ItemStack.EMPTY;
    }

    private static TagKey<Item> getReplacementTag(ItemStack incoming, CyberwareSlot targetType) {
        if (!(incoming.getItem() instanceof ICyberwareItem cw)) return null;
        return cw.getReplacedOrganItemTag(incoming, targetType);
    }

    private static boolean canReplaceExisting(ItemStack incoming, ItemStack existing, CyberwareSlot targetType) {
        if (existing.isEmpty()) return false;

        TagKey<Item> tag = getReplacementTag(incoming, targetType);
        if (tag == null) return true;
        return existing.is(tag);
    }


    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.ADVANCEDROBOSURGEON.get());
    }

    private boolean sideMatches(ItemStack stack, CyberwareSlot targetType) {

        if (stack.is(com.perigrine3.createcybernetics.util.ModTags.Items.LEFTARM_ITEMS)) {
            return targetType == CyberwareSlot.LARM;
        }
        if (stack.is(com.perigrine3.createcybernetics.util.ModTags.Items.RIGHTARM_ITEMS)) {
            return targetType == CyberwareSlot.RARM;
        }

        if (stack.is(com.perigrine3.createcybernetics.util.ModTags.Items.LEFTLEG_ITEMS)) {
            return targetType == CyberwareSlot.LLEG;
        }
        if (stack.is(com.perigrine3.createcybernetics.util.ModTags.Items.RIGHTLEG_ITEMS)) {
            return targetType == CyberwareSlot.RLEG;
        }

        return true;
    }

    private static boolean isDefaultOrganStack(ItemStack stack, CyberwareSlot slot, int idx) {
        if (stack.isEmpty()) return false;
        ItemStack def = DefaultOrgans.get(slot, idx);
        if (def == null || def.isEmpty()) return false;
        return ItemStack.isSameItemSameComponents(stack, def);
    }

    private static boolean stackReplacesOrgan(ItemStack stack) {
        if (!(stack.getItem() instanceof com.perigrine3.createcybernetics.api.ICyberwareItem cw)) return false;
        return cw.replacesOrgan();
    }

    private static int getMaxStacksPerSlotType(ItemStack stack, CyberwareSlot slotType) {
        if (stack.getItem() instanceof com.perigrine3.createcybernetics.api.ICyberwareItem cw) {
            return Math.max(1, cw.maxStacksPerSlotType(stack, slotType));
        }
        return 1;
    }

    private int countItemInSlotType(CyberwareSlot slotType, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0;

        int count = 0;

        for (int i = 0; i < getCapacity(slotType); i++) {
            int invIndex = AdvancedRobosurgeonSlotLayout.toInventoryIndex(slotType, i);
            if (invIndex < 0) continue;

            ItemStack inTe = blockEntity.inventory.getStackInSlot(invIndex);
            if (inTe.isEmpty()) continue;

            if (ItemStack.isSameItem(inTe, stack)) {
                count++;
            }
        }

        return count;
    }

    private boolean slotTypeHasItem(CyberwareSlot slotType, ItemStack stack) {
        return countItemInSlotType(slotType, stack) > 0;
    }

    private record SlotRef(CyberwareSlot slot, int idx) {}

    private SlotRef resolveSlotRef(int invIndex) {
        CyberwareSlot slot =
                AdvancedRobosurgeonSlotLayout.getSlotType(invIndex);

        int localIndex =
                AdvancedRobosurgeonSlotLayout.getLocalIndex(invIndex);

        if (slot == null || localIndex < 0 || localIndex >= getCapacity(slot)) {
            return null;
        }

        return new SlotRef(slot, localIndex);
    }

    private ItemStack getInstalledOrDefault(Player player, int invIndex) {
        PlayerCyberwareData data = player.getData(ModAttachments.CYBERWARE);
        if (data == null) return ItemStack.EMPTY;

        SlotRef ref = resolveSlotRef(invIndex);
        if (ref == null) return ItemStack.EMPTY;

        InstalledCyberware[] arr = data.getAll().get(ref.slot());
        if (arr != null && ref.idx() >= 0 && ref.idx() < arr.length) {
            InstalledCyberware installed = arr[ref.idx()];
            if (installed != null && installed.getItem() != null && !installed.getItem().isEmpty()) {
                return installed.getItem().copy();
            }
        }

        ItemStack def = DefaultOrgans.get(ref.slot(), ref.idx());
        return def == null ? ItemStack.EMPTY : def.copy();
    }

    private boolean keepInventoryActive() {
        return level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY);
    }

    private void clearAdvancedRobosurgeonInventoryAndFlags() {
        for (int i = 0; i < blockEntity.inventory.getSlots(); i++) {
            blockEntity.inventory.setStackInSlot(i, ItemStack.EMPTY);
            setInstalled(i, false);
            setStaged(i, false);
            setMarkedForRemoval(i, false);
        }
    }

    private boolean playerHasOnlyDefaultOrgans(PlayerCyberwareData data) {
        for (CyberwareSlot slot : CyberwareSlot.values()) {
            InstalledCyberware[] installed = data.getAll().get(slot);
            int mappedSize = getCapacity(slot);

            for (int i = 0; i < mappedSize; i++) {
                ItemStack def = DefaultOrgans.get(slot, i);
                if (def == null) def = ItemStack.EMPTY;

                ItemStack actual = ItemStack.EMPTY;
                if (installed != null && i < installed.length && installed[i] != null) {
                    actual = installed[i].getItem();
                    if (actual == null) actual = ItemStack.EMPTY;
                }

                if (actual.isEmpty()) continue;

                if (def.isEmpty()) return false;

                if (!ItemStack.isSameItemSameComponents(actual, def)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean AdvancedRobosurgeonHasAnyNonDefaultStacks() {
        for (CyberwareSlot slot : CyberwareSlot.values()) {
            int mappedSize = getCapacity(slot);

            for (int i = 0; i < mappedSize; i++) {
                int invIndex = AdvancedRobosurgeonSlotLayout.toInventoryIndex(slot, i);
                if (invIndex < 0) continue;

                ItemStack inTe = blockEntity.inventory.getStackInSlot(invIndex);
                if (inTe.isEmpty()) continue;

                ItemStack def = DefaultOrgans.get(slot, i);
                if (def == null) def = ItemStack.EMPTY;

                if (def.isEmpty()) return true;
                if (!ItemStack.isSameItemSameComponents(inTe, def)) return true;
            }
        }
        return false;
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(
                        playerInventory,
                        l + i * 9 + 9,
                        8 + l * 18,
                        84 + i * 18 + INVENTORY_Y_OFFSET));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(
                    playerInventory,
                    i, 8 + i * 18,
                    142 + INVENTORY_Y_OFFSET));
        }
    }
}