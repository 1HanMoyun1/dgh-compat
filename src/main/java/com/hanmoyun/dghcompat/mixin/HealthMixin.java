package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.CompatBridge;
import com.lastimp.dgh.common.capability.HealthCapability;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HealthCapability.class, remap = false)
public abstract class HealthMixin implements com.hanmoyun.dghcompat.HealthOwner {
    @Unique private LivingEntity dghcyber$owner;

    @Override
    public LivingEntity dghcompat$owner() {
        return dghcyber$owner;
    }

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void dghcyber$bind(LivingEntity entity, CallbackInfoReturnable<HealthCapability> cir) {
        dghcompat$bindOwner(entity);
        if (com.hanmoyun.dghcompat.corpse.Corpses.isCorpse(entity)) cir.setReturnValue((HealthCapability) (Object) this);
    }

    @Override
    public void dghcompat$bindOwner(LivingEntity entity) {
        dghcyber$owner = entity;
        var capability = (HealthCapability) (Object) this;
        for (var part : com.lastimp.dgh.common.enums.BodyComponents.VISIBLE_BODIES)
            com.hanmoyun.dghcompat.OrganCapacity.bind(capability, capability.getComponent(part));
        com.hanmoyun.dghcompat.BodyItems.identifyOrgans((HealthCapability) (Object) this, entity);
        if (com.hanmoyun.dghcompat.corpse.Corpses.isCorpse(entity)) {
            var health = (HealthCapability) (Object) this;
            com.hanmoyun.dghcompat.corpse.SealedBodyBags.bind(health);
            for (var part : com.lastimp.dgh.common.enums.BodyComponents.values())
                ((CorpseDisplayAccess) health.getComponent(part)).dghcompat$display(health);
            return;
        }
        CompatBridge.bind((HealthCapability) (Object) this, entity);
    }

    // The invocation exists starting with DGH 1.3.3.21, after its frame-rate guard.
    @Inject(method = "update", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/lastimp/dgh/api/DGH_API;refreshBodyFunction(Lcom/lastimp/dgh/common/capability/HealthCapability;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void prepareFunctions(LivingEntity entity, CallbackInfoReturnable<HealthCapability> ci) {
        com.hanmoyun.dghcompat.BodyFunctions.prepare((HealthCapability) (Object) this, entity);
    }

    @org.spongepowered.asm.mixin.injection.Redirect(method = {"canEat", "updateLabels"},
            at = @At(value = "INVOKE",
            target = "Lcom/lastimp/dgh/common/capability/bodyPart/base/AbstractBody;countOrganMatch(Lnet/minecraft/tags/TagKey;)I"))
    private int functionalOrganCount(com.lastimp.dgh.common.capability.bodyPart.base.AbstractBody body,
            net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag) {
        return com.hanmoyun.dghcompat.BodyFunctions.functionalCount((HealthCapability) (Object) this, body, tag);
    }

    @Inject(method = "safeSurgery", at = @At("HEAD"), cancellable = true)
    private void dghcyber$safeTable(CallbackInfoReturnable<Boolean> cir) {
        if (dghcyber$owner != null && CompatBridge.onCyberSurgeryBed(dghcyber$owner))
            cir.setReturnValue(true);
    }
}
