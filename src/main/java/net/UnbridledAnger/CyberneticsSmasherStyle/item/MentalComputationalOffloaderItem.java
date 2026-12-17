package net.UnbridledAnger.CyberneticsSmasherStyle.item;

import com.perigrine3.createcybernetics.api.CyberwareSlot;
import com.perigrine3.createcybernetics.api.ICyberwareItem;
import net.UnbridledAnger.CyberneticsSmasherStyle.common.MentalComputationalOffloaderHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Set;

public class MentalComputationalOffloaderItem extends Item implements ICyberwareItem {
    public MentalComputationalOffloaderItem(Properties properties) {
        super(properties);
    }

    @Override
    public Set<CyberwareSlot> getSupportedSlots() {
        return Set.of(CyberwareSlot.BRAIN);
    }

    @Override
    public boolean replacesOrgan() {
        return false;
    }

    @Override
    public Set<CyberwareSlot> getReplacedOrgans() {
        return Set.of();
    }

    @Override
    public int getHumanityCost() {
        return 0;
    }

    @Override
    public Set<Item> requiresCyberware(ItemStack installedStack, CyberwareSlot slot) {
        return Set.of(com.perigrine3.createcybernetics.item.ModItems.BRAINUPGRADES_CYBERBRAIN.get());
    }

    @Override
    public Set<Item> incompatibleCyberware(ItemStack installedStack, CyberwareSlot slot) {
        return Set.of(com.perigrine3.createcybernetics.item.ModItems.ORGANSUPGRADES_HEATENGINE.get());
    }

    @Override
    public void onInstalled(LivingEntity entity) {
        if (entity instanceof Player player && !player.level().isClientSide) {
            MentalComputationalOffloaderHandler.onInstalled(player);
        }
    }

    @Override
    public void onRemoved(LivingEntity entity) {
        if (entity instanceof Player player && !player.level().isClientSide) {
            MentalComputationalOffloaderHandler.removeBonus(player);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.smasherstyle.mental_computational_offloader.description")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.createcybernetics.hold_shift_down").withStyle(ChatFormatting.GRAY));
        }
    }
}
