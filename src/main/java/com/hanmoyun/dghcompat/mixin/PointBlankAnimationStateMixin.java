package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.integration.PointBlankArms;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.vicmatskiv.pointblank.client.controller.GunStateAnimationController$StateHandler", remap = false)
abstract class PointBlankAnimationStateMixin {
    @ModifyVariable(method = "resolveRenderedContext", at = @At("HEAD"), argsOnly = true)
    private static ItemDisplayContext inventoryHand(ItemDisplayContext side, @Local(argsOnly = true) Player player,
            @Local(argsOnly = true) ItemStack stack) {
        if (side == null || !side.firstPerson() || !PointBlankArms.leftMainGrip(player, stack)) return side;
        return side == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
    }
}
