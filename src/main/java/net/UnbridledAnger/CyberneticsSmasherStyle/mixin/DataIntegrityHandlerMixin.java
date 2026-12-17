package net.UnbridledAnger.CyberneticsSmasherStyle.mixin;

import net.UnbridledAnger.CyberneticsSmasherStyle.common.MentalComputationalOffloaderHandler;
import com.perigrine3.createcybernetics.common.capabilities.PlayerCyberwareData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.util.Mth;

@Mixin(value = com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.class, remap = false)
public abstract class DataIntegrityHandlerMixin {
    @Inject(method = "getIntegrityPercent", at = @At("RETURN"), cancellable = true, remap = false)
    private static void smasherstyle$useExpandedMaximum(Player player, CallbackInfoReturnable<Float> cir) {
        if (player == null) return;
        cir.setReturnValue(Mth.clamp((float) (com.perigrine3.createcybernetics.common.humanity.DataIntegrityHandler.getIntegrityPrecise(player)
                / Math.max(1, MentalComputationalOffloaderHandler.getMaxIntegrity(player))), 0.0F, 1.0F));
    }

    @Inject(
            method = "tickDataIntegrity(Lnet/minecraft/server/level/ServerPlayer;Lcom/perigrine3/createcybernetics/common/capabilities/PlayerCyberwareData;)V",
            at = @At("HEAD"), remap = false
    )
    private static void smasherstyle$initializeAndClampExpandedIntegrity(ServerPlayer player, PlayerCyberwareData data, CallbackInfo ci) {
        if (player == null || data == null) return;

        int maximum = MentalComputationalOffloaderHandler.getMaxIntegrity(player);
        if (!data.hasInitializedDataIntegrity()) {
            // Initialize at the actual maximum if the implant is already powered.
            data.setDataIntegrityPrecise(maximum);
        } else if (data.getDataIntegrityPrecise() > maximum) {
            // Also handles an Offloader being removed while its bonus was active.
            data.setDataIntegrityPrecise(maximum);
        }
    }

    @Inject(method = "restoreIntegrity(Lnet/minecraft/world/entity/player/Player;)V", at = @At("RETURN"), remap = false)
    private static void smasherstyle$restoreToExpandedMaximum(Player player, CallbackInfo ci) {
        if (player == null || player.level().isClientSide || !MentalComputationalOffloaderHandler.isPowered(player)) return;
        PlayerCyberwareData data = player.getData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE);
        if (data != null) data.setDataIntegrity(MentalComputationalOffloaderHandler.getMaxIntegrity(player));
    }

    @Inject(method = "restoreIntegrity(Lnet/minecraft/world/entity/player/Player;I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void smasherstyle$restoreWithinExpandedMaximum(Player player, int amount, CallbackInfo ci) {
        if (player == null || player.level().isClientSide || amount <= 0
                || !MentalComputationalOffloaderHandler.isPowered(player)) return;
        PlayerCyberwareData data = player.getData(com.perigrine3.createcybernetics.common.capabilities.ModAttachments.CYBERWARE);
        if (data == null) return;
        data.setDataIntegrityPrecise(Math.min(MentalComputationalOffloaderHandler.getMaxIntegrity(player),
                data.getDataIntegrityPrecise() + amount));
        if (player instanceof ServerPlayer serverPlayer) {
            com.perigrine3.createcybernetics.common.capabilities.ModAttachments.syncCyberware(serverPlayer);
        }
        ci.cancel();
    }
}
