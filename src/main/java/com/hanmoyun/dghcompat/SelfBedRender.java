package com.hanmoyun.dghcompat;

import dev.dyslexic.cinematic.client.Scene;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/** Client-only path, reached only while explicitly drawing the patient's own body. */
public final class SelfBedRender {
    private SelfBedRender() {}

    public static boolean applyLimbs(net.minecraft.client.model.PlayerModel<?> model) {
        if (!(Scene.station instanceof TreatmentScene scene)) return false;
        var health = scene.patientHealth();
        model.rightLeg.visible = legVisible(health, com.lastimp.dgh.common.enums.BodyComponents.RIGHT_LEG);
        model.leftLeg.visible = legVisible(health, com.lastimp.dgh.common.enums.BodyComponents.LEFT_LEG);
        model.rightPants.visible = model.rightLeg.visible;
        model.leftPants.visible = model.leftLeg.visible;
        model.rightArm.visible = scene.showBodyArm(true);
        model.leftArm.visible = scene.showBodyArm(false);
        model.rightSleeve.visible = model.rightArm.visible;
        model.leftSleeve.visible = model.leftArm.visible;
        return true;
    }

    private static boolean legVisible(com.lastimp.dgh.common.capability.HealthCapability health,
            com.lastimp.dgh.common.enums.BodyComponents part) {
        if (health == null) return false;
        var body = health.getComponent(part);
        return !body.abnormal(com.lastimp.dgh.common.capability.bodyPart.base.BodyCondition.SURGICAL_AMPUTATION)
                && !body.abnormal(com.lastimp.dgh.common.capability.bodyPart.base.BodyCondition.TRAUMATIC_AMPUTATION);
    }

    static BlockPos bed(Player player) {
        return player == Minecraft.getInstance().player
                        && Scene.station instanceof TreatmentScene scene
                        && scene.renderingSelf()
                ? scene.renderBed()
                : null;
    }
}
