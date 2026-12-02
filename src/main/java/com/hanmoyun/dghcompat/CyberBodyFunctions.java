package com.hanmoyun.dghcompat;

import com.lastimp.dgh.api.DGH_API;
import com.lastimp.dgh.api.bodyFunction.*;
import com.lastimp.dgh.common.capability.HealthCapability;
import com.lastimp.dgh.common.capability.bodyPart.base.AbstractBody;
import com.lastimp.dgh.common.capability.bodyPart.base.BodyCondition;

import com.lastimp.dgh.common.tags.ModTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

import java.util.*;

import static com.lastimp.dgh.common.enums.BodyComponents.*;

final class CyberBodyFunctions implements IBodyFunctionProvider {
    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(CompatMod.ID, "createcybernetics");
    private static final BodyFunctionSnapshot EMPTY = new BodyFunctionSnapshot(ID, Map.of());
    private static final ResourceLocation INACTIVE =
            ResourceLocation.fromNamespaceAndPath(CompatMod.ID, "inactive_replacement");
    private static final Set<BodyFunctionKey> SUPPORTED = Set.of(
            new BodyFunctionKey(HEAD, ModTags.BRAIN), new BodyFunctionKey(HEAD, ModTags.EYE),
            new BodyFunctionKey(TORSO, ModTags.HEART), new BodyFunctionKey(TORSO, ModTags.LUNGS),
            new BodyFunctionKey(TORSO, ModTags.KIDNEY), new BodyFunctionKey(TORSO, ModTags.LIVER),
            new BodyFunctionKey(TORSO, ModTags.STOMACH), new BodyFunctionKey(LEFT_ARM, ModTags.LIMB),
            new BodyFunctionKey(RIGHT_ARM, ModTags.LIMB), new BodyFunctionKey(LEFT_LEG, ModTags.LIMB),
            new BodyFunctionKey(RIGHT_LEG, ModTags.LIMB));

    // Values contain only immutable counts and identifiers, never references back to the patient.
    private static final Map<LivingEntity, BodyFunctionSnapshot> snapshots = new WeakHashMap<>();

    static void register() {
        DGH_API.registerBodyFunctionProvider(new CyberBodyFunctions());
    }

    @Override public ResourceLocation id() { return ID; }
    @Override public Set<BodyFunctionKey> supportedFunctions() { return SUPPORTED; }

    @Override
    public SnapshotReadResult apply(LivingEntity entity) {
        var snapshot = snapshots.get(entity);
        return snapshot == null ? SnapshotReadResult.notReady("No current Cybernetics snapshot")
                : SnapshotReadResult.ready(snapshot);
    }

    static void prepare(HealthCapability health, LivingEntity entity) {
        var loadout = CompatBridge.snapshot(health.getComponent(HEAD));
        var bindings = health.getBodyFunctionBinding();
        if (bindings.isEmpty() && !loadout.hasReplacements()) {
            snapshots.remove(entity);
            return;
        }
        var previous = bindings.stream().filter(b -> ID.equals(b.providerId())).findFirst();
        if (loadout == CyberSnapshot.UNAVAILABLE || CyberApi.adapterFailed()) {
            snapshots.remove(entity);
            return;
        }
        if (!loadout.hasReplacements()) {
            if (previous.isEmpty()) {
                snapshots.remove(entity);
            } else {
                if (!previous.get().managedFunctions().isEmpty()) health.setBodyFunctionBinding(ID, Set.of(), 1);
                snapshots.put(entity, EMPTY);
            }
            return;
        }

        Map<BodyFunctionKey, FunctionState> states = new HashMap<>();
        for (var key : SUPPORTED) {
            var state = state(health.getComponent(key.part()), key, loadout);
            if (state != null && bindings.stream().noneMatch(b -> !ID.equals(b.providerId())
                    && b.managedFunctions().contains(key))) states.put(key, state);
        }
        if (previous.isPresent() ? !previous.get().managedFunctions().equals(states.keySet())
                || previous.get().schemaVersion() != 1 : !states.isEmpty()) {
            health.setBodyFunctionBinding(ID, states.keySet(), 1);
        }
        if (states.isEmpty()) snapshots.put(entity, EMPTY);
        else snapshots.put(entity, new BodyFunctionSnapshot(ID, states));
    }

    private static FunctionState state(AbstractBody body, BodyFunctionKey key, CyberSnapshot loadout) {
        String part = key.part().name();
        int present;
        int working;
        if (key.tag().equals(ModTags.LIMB)) {
            if (!loadout.hasLimb(part) || body.abnormal(BodyCondition.SURGICAL_AMPUTATION)
                    || body.abnormal(BodyCondition.TRAUMATIC_AMPUTATION)) return null;
            present = 1;
            working = loadout.workingLimb(part) ? 1 : 0;
        } else {
            String organ = key.tag().location().getPath();
            int replaced = loadout.replaced(part, organ);
            if (replaced == 0) return null;
            present = body.countOrganMatch(key.tag());
            working = CompatRules.workingUnits(present, replaced, loadout.workingReplacements(part, organ));
        }
        return new FunctionState(present, working, working < present ? Set.of(INACTIVE) : Set.of());
    }

    static OptionalInt managedCount(HealthCapability health, AbstractBody body, TagKey<Item> tag) {
        var owner = ((HealthOwner) health).dghcompat$owner();
        if (owner == null || owner.level().isClientSide()) return OptionalInt.empty();
        var snapshot = snapshots.get(owner);
        if (snapshot == null || snapshot.states().isEmpty()) return OptionalInt.empty();
        var key = new BodyFunctionKey(body.getBodyType(), tag);
        if (!snapshot.states().containsKey(key)) return OptionalInt.empty();
        return DGH_API.bodyFunctionAPI.effectiveCount(health, key);
    }
}
