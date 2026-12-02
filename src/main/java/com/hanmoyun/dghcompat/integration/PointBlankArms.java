package com.hanmoyun.dghcompat.integration;

import com.hanmoyun.dghcompat.mixin.PointBlankGripAccess;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.entity.player.Player;

public final class PointBlankArms {
    private PointBlankArms() {}

    /** Point Blank stores gun state by inventory hand, but animates physical arm bones. */
    public static boolean leftMainGrip(Player player, ItemStack stack) {
        return player != null && stack != null && player.getMainArm() == HumanoidArm.LEFT
                && stack.getItem() instanceof PointBlankGripAccess gun && gun.dghcompat$allowsOneHand(stack);
    }

    /** Use the gun stack's native dual-wield capability, including its attachments. */
    public static boolean reloadBlocked(Player player, net.minecraft.world.item.ItemStack stack) {
        if (player == null
                || stack == null
                || !(stack.getItem()
                        instanceof com.hanmoyun.dghcompat.mixin.PointBlankGripAccess gun))
            return false;
        boolean main = stack != player.getOffhandItem();
        return disabled(player, main)
                || (main && disabled(player, false) && !gun.dghcompat$allowsOneHand(stack));
    }

    public static boolean disabled(Player player, boolean mainHand) {
        if (player == null) return false;
        return com.hanmoyun.dghcompat.ArmState.blocked(
                player,
                mainHand
                        ? net.minecraft.world.InteractionHand.MAIN_HAND
                        : net.minecraft.world.InteractionHand.OFF_HAND);
    }
}
