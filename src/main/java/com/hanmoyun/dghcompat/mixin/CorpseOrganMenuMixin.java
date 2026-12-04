package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.TreatmentArms;
import com.hanmoyun.dghcompat.corpse.Corpses;
import com.hanmoyun.dghcompat.treatment.TreatmentService;
import com.lastimp.dgh.common.capability.HealthCapability;
import com.lastimp.dgh.common.capability.bodyPart.base.BodyCondition;
import com.lastimp.dgh.common.enums.BodyComponents;
import com.lastimp.dgh.common.menu.HealthMenu;
import com.lastimp.dgh.common.utils.Utils;
import com.lastimp.dgh.compact.organBridge.OrganSurgeryPlan;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The upstream external surgery plan belongs to the viewer. Bedside treatment of another
 * entity only opens that patient's native DGH organ slots. */
@Mixin(value = HealthMenu.class, remap = false)
abstract class CorpseOrganMenuMixin {
    @Shadow private BodyComponents organComponent;
    @Shadow private boolean organViewActive;

    @Inject(method = "selectOrganComponent", at = @At("HEAD"), cancellable = true)
    private void selectPatient(Player viewer, int selection, CallbackInfo ci) {
        var menu = (HealthMenu) (Object) this;
        if (!(viewer instanceof ServerPlayer doctor) || menu.targetEntity.equals(doctor.getUUID())) return;
        if (selection > 0 && selection <= BodyComponents.values().length)
            TreatmentService.organMode(doctor, menu.containerId, selection - 1, true);
        else menu.setOrganView(false, null, null);
        ci.cancel();
    }

    @Inject(method = "incisionOpen", at = @At("HEAD"), cancellable = true)
    private void patientIncision(ServerPlayer doctor, CallbackInfoReturnable<Boolean> ci) {
        var menu = (HealthMenu) (Object) this;
        if (menu.targetEntity.equals(doctor.getUUID())) return;
        var patient = Utils.getLivingWithHealth(doctor.serverLevel(), menu.targetEntity);
        ci.setReturnValue(organViewActive && organComponent != null && doctor.containerMenu == menu
                && menu.stillValid(doctor) && patient != null && patient.isAlive()
                && doctor.distanceToSqr(patient) <= 36 && Corpses.onSurgeryBed(patient)
                && !Corpses.blocksTreatment(patient) && HealthCapability.canApplyHealing(doctor)
                && TreatmentArms.canOperate(doctor, false, organComponent)
                && HealthCapability.getAndApply(patient,
                        h -> h.getComponent(organComponent).abnormal(BodyCondition.RETRACTED_SKIN), false));
    }

    @WrapOperation(method = {"broadcastChanges", "stillValid"}, at = @At(value = "INVOKE",
            target = "Lcom/lastimp/dgh/compact/organBridge/OrganSurgeryPlan;canContinue(Lnet/minecraft/server/level/ServerPlayer;)Z"))
    private boolean keepPatientView(OrganSurgeryPlan plan, ServerPlayer doctor, Operation<Boolean> original) {
        return !((HealthMenu) (Object) this).targetEntity.equals(doctor.getUUID()) || original.call(plan, doctor);
    }

    @Inject(method = "refreshCompatPages", at = @At("HEAD"), cancellable = true)
    private void onlyShowOwnImplants(ServerPlayer viewer, CallbackInfo ci) {
        if (!((HealthMenu) (Object) this).targetEntity.equals(viewer.getUUID())) ci.cancel();
    }
}
