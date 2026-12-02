package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.ArmState;

import com.hanmoyun.dghcompat.integration.PointBlankArms;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vicmatskiv.pointblank.client.GunClientState;
import com.vicmatskiv.pointblank.client.render.HierarchicalRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.vicmatskiv.pointblank.client.render.GunItemRenderer", remap = false)
abstract class PointBlankArmModelMixin {
    @WrapOperation(method = "lambda$renderByItem$0", at = @At(value = "INVOKE",
            target = "Lcom/vicmatskiv/pointblank/client/GunClientState;getState(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;IZ)Lcom/vicmatskiv/pointblank/client/GunClientState;"))
    private GunClientState stateForInventoryHand(Player player, ItemStack stack, int slot, boolean offhand,
            Operation<GunClientState> original, @Local(argsOnly = true) ItemDisplayContext side) {
        if (side.firstPerson() && PointBlankArms.leftMainGrip(player, stack)) {
            offhand = side == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
            slot = offhand ? 40 : player.getInventory().selected;
        }
        return original.call(player, stack, slot, offhand);
    }

    @ModifyExpressionValue(method = "renderCubesOfBone", at = @At(value = "INVOKE",
            target = "Lcom/vicmatskiv/pointblank/item/GunItem$OperableGunContext;offhand()Z"))
    private boolean usesLeftBone(boolean offhand) {
        return leftMainGrip() ? !offhand : offhand;
    }

    @Unique
    private static boolean leftMainGrip() {
        return PointBlankArms.leftMainGrip(Minecraft.getInstance().player, HierarchicalRenderContext.getRootItemStack());
    }

    @Inject(method = "renderLeftArm", at = @At("HEAD"), cancellable = true)
    private void left(CallbackInfo ci) {
        var p = Minecraft.getInstance().player;
        if (p != null && !ArmState.visible(p, leftMainGrip() ? HumanoidArm.LEFT : p.getMainArm().getOpposite())) ci.cancel();
    }

    @Inject(method = "renderRightArm", at = @At("HEAD"), cancellable = true)
    private void right(CallbackInfo ci) {
        var p = Minecraft.getInstance().player;
        if (p != null && !ArmState.visible(p, leftMainGrip() ? HumanoidArm.RIGHT : p.getMainArm())) ci.cancel();
    }
}
