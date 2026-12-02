package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.BodyFunctions;
import com.lastimp.dgh.common.capability.HealthCapability;
import com.lastimp.dgh.common.capability.bodyPart.bodies.Torso;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Torso.class, remap = false)
abstract class TorsoFunctionMixin {
    private static final String COUNT =
            "Lcom/lastimp/dgh/common/capability/bodyPart/bodies/Torso;countOrganMatch(Lnet/minecraft/tags/TagKey;)I";

    @Redirect(method = "handleRespiratoryArrest", at = @At(value = "INVOKE", target = COUNT))
    private int functionalCount(Torso body, TagKey<Item> tag, HealthCapability health) {
        return BodyFunctions.functionalCount(health, body, tag);
    }

    @Redirect(method = "handleFibrillation", at = @At(value = "INVOKE", target = COUNT))
    private int workingHeart(Torso body, TagKey<Item> tag, HealthCapability health, LivingEntity entity) {
        return BodyFunctions.functionalCount(health, body, tag);
    }
}
