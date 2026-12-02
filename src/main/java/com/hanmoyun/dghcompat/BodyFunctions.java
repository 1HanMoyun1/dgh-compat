package com.hanmoyun.dghcompat;

import com.lastimp.dgh.common.capability.HealthCapability;
import com.lastimp.dgh.common.capability.bodyPart.base.AbstractBody;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/** Isolate the optional 1.3.3.21 classes from installations running an older DGH. */
public final class BodyFunctions {
    private static boolean enabled;

    private BodyFunctions() {}

    public static void initialize() {
        try {
            Class.forName("com.lastimp.dgh.api.bodyFunction.IBodyFunctionProvider", false,
                    BodyFunctions.class.getClassLoader());
        } catch (ClassNotFoundException olderDgh) {
            return;
        }
        CyberBodyFunctions.register();
        enabled = true;
    }

    public static void prepare(HealthCapability health, LivingEntity entity) {
        if (enabled && !entity.level().isClientSide()) CyberBodyFunctions.prepare(health, entity);
    }

    public static int functionalCount(HealthCapability health, AbstractBody body, TagKey<Item> tag) {
        if (enabled) {
            var count = CyberBodyFunctions.managedCount(health, body, tag);
            if (count.isPresent()) return count.getAsInt();
        }
        return body.countOrganMatch(tag);
    }
}
