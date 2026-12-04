package com.hanmoyun.dghcompat.mixin;


import com.lastimp.dgh.common.capability.HealthCapability;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HealthCapability.class, remap = false)
public abstract class HealthMixin implements com.hanmoyun.dghcompat.HealthOwner {
    @Unique private LivingEntity dghcompat$owner;

    @Override
    public LivingEntity dghcompat$owner() {
        return dghcompat$owner;
    }

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void dghcompat$bind(LivingEntity entity, CallbackInfoReturnable<HealthCapability> cir) {
        dghcompat$bindOwner(entity);
        if (com.hanmoyun.dghcompat.corpse.Corpses.isCorpse(entity)) cir.setReturnValue((HealthCapability) (Object) this);
    }

    @Override
    public void dghcompat$bindOwner(LivingEntity entity) {
        dghcompat$owner = entity;
        var capability = (HealthCapability) (Object) this;
        for (var part : com.lastimp.dgh.common.enums.BodyComponents.VISIBLE_BODIES)
            com.hanmoyun.dghcompat.OrganCapacity.bind(capability, capability.getComponent(part));
        com.hanmoyun.dghcompat.BodyItems.identifyOrgans((HealthCapability) (Object) this, entity);
        if (com.hanmoyun.dghcompat.corpse.Corpses.isCorpse(entity)) {
            var health = (HealthCapability) (Object) this;
            com.hanmoyun.dghcompat.corpse.SealedBodyBags.bind(health);
            for (var part : com.lastimp.dgh.common.enums.BodyComponents.values())
                ((CorpseDisplayAccess) health.getComponent(part)).dghcompat$display(health);
        }
    }
}
