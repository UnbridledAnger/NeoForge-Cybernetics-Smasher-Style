
package net.UnbridledAnger.CyberneticsSmasherStyle.mixin;

import com.perigrine3.createcybernetics.block.SurgeryChamberBlockTop;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SurgeryChamberBlockTop.class, remap = false)
public abstract class SurgeryChamberBlockTopMixin {

    @Inject(
            method = "hasRoboSurgeonAbove",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void smasherstyle$recognizeAdvancedRobosurgeon(
            Level level,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (level.getBlockState(pos.above()).is(ModBlocks.ADVANCEDROBOSURGEON.get())) {
            cir.setReturnValue(true);
        }
    }
}