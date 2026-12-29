package com.hanmoyun.dghcompat.mixin;

import com.lastimp.dgh.common.block.OperatingBedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BedBlock.class)
abstract class OperatingBedUseMixin {
    // Transport and treatment have their own handlers. Never fall through to vanilla bed use.
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void dghcompat$noSleep(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit, CallbackInfoReturnable<InteractionResult> result) {
        if (state.getBlock() instanceof OperatingBedBlock)
            result.setReturnValue(InteractionResult.CONSUME);
    }
}
