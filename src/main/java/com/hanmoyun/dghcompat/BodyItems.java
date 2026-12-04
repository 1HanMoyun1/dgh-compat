package com.hanmoyun.dghcompat;

import com.hanmoyun.dghcompat.corpse.CorpseEntity;
import com.lastimp.dgh.common.capability.HealthCapability;
import com.lastimp.dgh.common.enums.BodyComponents;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class BodyItems {
    private static final String KEY = "dghcompat:body_part";

    private BodyItems() {}

    public static void identifyOrgans(HealthCapability health, LivingEntity patient) {
        if (patient.level().isClientSide()) return;
        for (BodyComponents part : BodyComponents.VISIBLE_BODIES) {
            var organ = health.getComponent(part).organ();
            for (int i = 0; i < organ.getSlots(); i++) {
                var stack = organ.getStackInSlot(i);
                if (stack.isEmpty()) continue;
                if (data(stack).hasUUID("owner")) {
                    AnatomicalItems.stamp(stack);
                    continue;
                }
                identify(stack, patient, part);
                organ.setStackInSlot(i, stack);
            }
        }
    }

    private static void identify(ItemStack stack, LivingEntity patient, BodyComponents part) {
        var persistent = patient.getPersistentData();
        var owner =
                persistent.hasUUID("dghcompat:deceased_uuid")
                        ? persistent.getUUID("dghcompat:deceased_uuid")
                        : patient.getUUID();
        if (patient instanceof CorpseEntity corpse && corpse.visual().hasUUID("owner"))
            owner = corpse.visual().getUUID("owner");
        var data = new CompoundTag();
        data.putUUID("owner", owner);
        data.putString("name", patient.getName().getString());
        data.putString("part", part.name());
        save(stack, data);
        AnatomicalItems.stamp(stack);
    }

    static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag()
                .getCompound(KEY);
    }

    private static void save(ItemStack stack, CompoundTag data) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(KEY, data));
    }

    public static void tooltip(ItemTooltipEvent event) {
        var data = data(event.getItemStack());
        if (!data.contains("owner")) return;
        try {
            var part = BodyComponents.valueOf(data.getString("part"));
            event.getToolTip()
                    .add(
                            Component.translatable(
                                    "dghcompat.body.origin",
                                    data.getString("name"),
                                    PartNames.name(part)));
        } catch (IllegalArgumentException ignored) {
            return;
        }
    }
}
