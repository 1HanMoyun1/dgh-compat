package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.BodyFunctions;
import com.lastimp.dgh.common.capability.HealthCapability;
import com.lastimp.dgh.common.capability.bodyPart.bodies.Head;
import net.minecraft.tags.TagKey;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Head.class, remap = false)
abstract class HeadFunctionMixin {
    private static final String COUNT =
            "Lcom/lastimp/dgh/common/capability/bodyPart/bodies/Head;countOrganMatch(Lnet/minecraft/tags/TagKey;)I";

    @Redirect(method = "handleBrainDamage", at = @At(value = "INVOKE", target = COUNT))
    private int functionalCount(Head body, TagKey<Item> tag, HealthCapability health) {
        return BodyFunctions.functionalCount(health, body, tag);
    }

}
