package net.UnbridledAnger.CyberneticsSmasherStyle.mixin;

import net.UnbridledAnger.CyberneticsSmasherStyle.common.MentalComputationalOffloaderHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = com.perigrine3.createcybernetics.effect.CyberpsychosisSeverity.class, remap = false)
public abstract class CyberpsychosisSeverityMixin {
    @Inject(method = "getMaxHumanity", at = @At("RETURN"), cancellable = true, remap = false)
    private static void smasherstyle$expandedMaximum(Player player, CallbackInfoReturnable<Integer> cir) {
        if (player != null && com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.usesDataIntegrity(player)) {
            cir.setReturnValue(MentalComputationalOffloaderHandler.getMaxIntegrity(player));
        }
    }
}
