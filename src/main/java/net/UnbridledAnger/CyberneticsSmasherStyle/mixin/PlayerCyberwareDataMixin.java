package net.UnbridledAnger.CyberneticsSmasherStyle.mixin;

import net.UnbridledAnger.CyberneticsSmasherStyle.common.MentalComputationalOffloaderHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = com.perigrine3.createcybernetics.common.capabilities.PlayerCyberwareData.class, remap = false)
public abstract class PlayerCyberwareDataMixin {
    @ModifyArg(
            method = "setDataIntegrityPrecise(D)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(DDD)D", remap = true),
            index = 2, remap = false
    )
    private double smasherstyle$allowExpandedIntegrity(double originalMaximum) {
        return originalMaximum + MentalComputationalOffloaderHandler.getConfiguredBonus();
    }

    @ModifyArg(
            method = "deserializeNBT(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(DDD)D", remap = true),
            index = 2, remap = false
    )
    private double smasherstyle$loadExpandedIntegrity(double originalMaximum) {
        return originalMaximum + MentalComputationalOffloaderHandler.getConfiguredBonus();
    }
}
