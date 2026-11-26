package net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.surgery.advancedrobosurgeon;

import com.perigrine3.createcybernetics.api.CyberwareSlot;
import com.perigrine3.createcybernetics.api.ICyberwareItem;
import com.perigrine3.createcybernetics.common.surgery.DefaultOrgans;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class AdvancedRobosurgeonSlotItemHandler extends SlotItemHandler {

    private boolean active = true;
    private final CyberwareSlot slotType;

    public AdvancedRobosurgeonSlotItemHandler(
            ItemStackHandler handler,
            int index,
            int x,
            int y,
            CyberwareSlot slotType
    ) {
        super(handler, index, x, y);
        this.slotType = slotType;
    }

    public CyberwareSlot getSlotType() {
        return slotType;
    }


    public void setActiveFlag(boolean active) {
        this.active = active;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (!active || slotType == null || stack.isEmpty()) {
            return false;
        }

        int inventoryIndex = getSlotIndex();

        CyberwareSlot mappedSlot =
                AdvancedRobosurgeonSlotLayout.getSlotType(inventoryIndex);

        if (mappedSlot != slotType) {
            return false;
        }

        int localIndex =
                AdvancedRobosurgeonSlotLayout.getLocalIndex(inventoryIndex);

        if (localIndex < 0 || localIndex >= slotType.size) {
            return false;
        }

        if (DefaultOrgans.isOrganForSlot(stack, slotType)) {
            return true;
        }

        if (stack.getItem() instanceof ICyberwareItem cyberware) {
            return cyberware.supportsSlot(slotType);
        }

        return false;
    }

    @Override
    public boolean mayPickup(Player player) {
        return active;
    }


    @Override
    public boolean isActive() {
        if (!active || slotType == null) {
            return false;
        }

        int localIndex = AdvancedRobosurgeonSlotLayout.getLocalIndex(getSlotIndex());

        return localIndex >= 0 && localIndex < slotType.size;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }

}