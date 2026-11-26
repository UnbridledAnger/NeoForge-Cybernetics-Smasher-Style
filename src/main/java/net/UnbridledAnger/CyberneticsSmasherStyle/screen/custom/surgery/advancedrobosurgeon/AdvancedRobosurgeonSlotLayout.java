
package net.UnbridledAnger.CyberneticsSmasherStyle.screen.custom.surgery.advancedrobosurgeon;

import com.perigrine3.createcybernetics.api.CyberwareSlot;

public final class AdvancedRobosurgeonSlotLayout {

    public static final int SLOTS_PER_BODY_PART = 100;
    public static final int TOTAL_SLOTS =
            CyberwareSlot.values().length * SLOTS_PER_BODY_PART;

    private AdvancedRobosurgeonSlotLayout() {}

    public static int toInventoryIndex(CyberwareSlot slot, int localIndex) {
        if (slot == null || localIndex < 0 || localIndex >= SLOTS_PER_BODY_PART) {
            return -1;
        }

        return slot.ordinal() * SLOTS_PER_BODY_PART + localIndex;
    }

    public static CyberwareSlot getSlotType(int inventoryIndex) {
        if (inventoryIndex < 0 || inventoryIndex >= TOTAL_SLOTS) {
            return null;
        }

        return CyberwareSlot.values()[inventoryIndex / SLOTS_PER_BODY_PART];
    }

    public static int getLocalIndex(int inventoryIndex) {
        if (inventoryIndex < 0 || inventoryIndex >= TOTAL_SLOTS) {
            return -1;
        }

        return inventoryIndex % SLOTS_PER_BODY_PART;
    }

    public static int getLegacyCount(CyberwareSlot slot) {
        return switch (slot) {
            case BRAIN, EYES, RLEG, LLEG, MUSCLE, BONE, SKIN -> 5;
            case HEART, LUNGS, ORGANS, RARM, LARM -> 6;
        };
    }

    public static int getLegacyIndex(CyberwareSlot slot, int localIndex) {
        if (localIndex < 0 || localIndex >= getLegacyCount(slot)) {
            return -1;
        }

        int index = 0;

        for (CyberwareSlot current : CyberwareSlot.values()) {
            if (current == slot) {
                return index + localIndex;
            }

            index += getLegacyCount(current);
        }

        return -1;
    }
}
