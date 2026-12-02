package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.integration.PointBlankArms;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.vicmatskiv.pointblank.item.GunItem.OperableGunContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.vicmatskiv.pointblank.item.GunItem", remap = false)
abstract class PointBlankGripAnimationMixin {
    @ModifyExpressionValue(method = "resolveDualWieldAnimationName", at = @At(value = "INVOKE",
            target = "Lcom/vicmatskiv/pointblank/item/GunItem$OperableGunContext;offhand()Z"))
    private boolean selectLeftAnimation(boolean offhand, @Local(argsOnly = true) LivingEntity holder,
            @Local(argsOnly = true) ItemStack stack) {
        return holder instanceof Player player && PointBlankArms.leftMainGrip(player, stack) ? !offhand : offhand;
    }

    @ModifyReturnValue(method = "shouldUseRightHandOnlyMainGrip", at = @At("RETURN"))
    private static boolean rightGrip(boolean original, Player player, OperableGunContext context) {
        if (context != null && PointBlankArms.leftMainGrip(player, context.itemStack())) return context.offhand();
        return original;
    }
}
