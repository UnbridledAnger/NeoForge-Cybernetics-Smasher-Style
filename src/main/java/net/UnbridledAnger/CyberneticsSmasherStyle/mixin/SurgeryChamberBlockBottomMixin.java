package net.UnbridledAnger.CyberneticsSmasherStyle.mixin;

import com.perigrine3.createcybernetics.block.SurgeryChamberBlockBottom;
import net.UnbridledAnger.CyberneticsSmasherStyle.block.entity.AdvancedRobosurgeonBlockEntity;
import net.UnbridledAnger.CyberneticsSmasherStyle.common.surgery.AdvancedRobosurgeonSurgeryHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SurgeryChamberBlockBottom.class, remap = false)
public abstract class SurgeryChamberBlockBottomMixin {

    @Inject(
            method = "toggleChamber",
            at = @At("TAIL"),
            remap = false
    )
    private static void smasherstyle$handleAdvancedSurgery(
            Level level,
            BlockPos bottomPos,
            Player player,
            CallbackInfo ci
    ) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockState bottomState = level.getBlockState(bottomPos);

        if (!bottomState.hasProperty(SurgeryChamberBlockBottom.OPENED)) {
            return;
        }

        // Opening the chamber cancels Advanced Robosurgeon surgery.
        if (bottomState.getValue(SurgeryChamberBlockBottom.OPENED)) {
            AdvancedRobosurgeonSurgeryHandler.cancelIfActive(
                    serverLevel,
                    bottomPos,
                    true
            );
            return;
        }

        // The Advanced Robosurgeon is two blocks above the chamber bottom.
        BlockPos surgeonPos = bottomPos.above(2);

        if (level.getBlockEntity(surgeonPos) instanceof AdvancedRobosurgeonBlockEntity) {
            AdvancedRobosurgeonSurgeryHandler.tryStartForClosedChamber(
                    serverLevel,
                    bottomPos
            );
        }
    }
}