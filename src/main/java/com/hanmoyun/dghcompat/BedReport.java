package com.hanmoyun.dghcompat;

import com.lastimp.dgh.common.PlatformService;
import com.lastimp.dgh.common.capability.bodyPart.ConditionAccessor;
import com.lastimp.dgh.common.enums.BodyComponents;
import com.lastimp.dgh.common.item.tool.HealthScanner;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Produce only the observations permitted by the doctor's current inventory. */
final class BedReport {
    private BedReport() {}

    static boolean carries(ServerPlayer doctor, int tool) {
        var item = BedToolPackets.scanner(tool);
        return doctor.getInventory().contains(stack -> stack.is(item))
                || doctor.getOffhandItem().is(item);
    }

    static CompoundTag examine(ServerPlayer doctor, LivingEntity patient) {
        var report = new CompoundTag();
        boolean detailed = carries(doctor, BedToolPackets.HEALTH);
        boolean blood = carries(doctor, BedToolPackets.BLOOD);
        report.putBoolean("detailed", detailed);
        var conditions = detailed ? HealthScanner.healthScannerConditions() : HealthScanner.eyesightConditions();
        // This is a read. getAndApply also saves and broadcasts the entire DGH attachment.
        PlatformService.CAPABILITY_HELPER.getHealth(patient).ifPresent(health -> {
            for (var part : BodyComponents.VISIBLE_BODIES) {
                var body = health.getComponent(part);
                var findings = new CompoundTag();
                for (var key : conditions) {
                    // DGH interpolates displayValue after each change. Sample current visible
                    // values without exposing hidden symptoms or waiting for the animation.
                    if (!body.abnormal(key)) continue;
                    if (detailed) findings.putFloat(key.toString(), Math.min(2f, body.getConditionValue(key)));
                    else findings.putBoolean("dghcompat.bed.sign." + sign(key.getPath()), true);
                }
                report.put(part.name(), findings);
            }
            if (blood) {
                var sample = health.getComponent(BodyComponents.BLOOD);
                var findings = new CompoundTag();
                for (var key : ConditionAccessor.bloodConditions()) {
                    if (sample.abnormal(key)) findings.putFloat(key.toString(), sample.getConditionValue(key));
                }
                report.put("blood", findings);
            }
        });
        return report;
    }

    private static String sign(String key) {
        if (key.contains("bleed") || key.contains("blood")) return "blood";
        if (key.contains("bandag") || key.contains("suture") || key.contains("splint")) return "dressed";
        if (key.contains("bone") || key.contains("fracture") || key.contains("amput")) return "shape";
        if (key.contains("burn") || key.contains("bruise") || key.contains("frost")) return "skin";
        if (key.contains("wound") || key.contains("cut") || key.contains("tear")) return "wound";
        return "other";
    }
}
