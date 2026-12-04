package com.hanmoyun.dghcompat;

import com.lastimp.dgh.common.enums.BodyComponents;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class AnatomicalItems {
    private AnatomicalItems() {}

    private static String kind(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = id.getPath();
        if (id.getNamespace().equals("dgh")) {
            return switch (path) {
                case "human_hand", "human_leg" ->
                        BodyItems.data(stack).getString("part").toLowerCase(java.util.Locale.ROOT);
                case "brain",
                                "spinal_cord",
                                "eye",
                                "heart",
                                "kidney",
                                "liver",
                                "lungs",
                                "stomach",
                                "muscle",
                                "neuro",
                                "skin" ->
                        path;
                default -> "";
            };
        }
        return "";
    }

    public static void stamp(ItemStack stack) {
        String kind = kind(stack);
        if (kind.isEmpty()) return;
        var origin = BodyItems.data(stack);
        var existingName = stack.get(DataComponents.ITEM_NAME);
        boolean bridgeName =
                existingName != null
                        && existingName.getContents()
                                instanceof
                                net.minecraft.network.chat.contents.TranslatableContents translated
                        && translated.getKey().equals("dghcompat.body.name");
        if (origin.hasUUID("owner") && (existingName == null || bridgeName)) {
            Component name;
            try {
                var part = BodyComponents.valueOf(origin.getString("part"));
                name =
                        BodyComponents.EXTREMITIES.contains(part)
                                        && (kind.endsWith("_arm") || kind.endsWith("_leg"))
                                ? PartNames.name(part)
                                : Component.translatable(stack.getItem().getDescriptionId());
            } catch (IllegalArgumentException ignored) {
                return;
            }
            var localized =
                    Component.translatable("dghcompat.body.name", origin.getString("name"), name);
            if (!localized.equals(existingName)) stack.set(DataComponents.ITEM_NAME, localized);
        }
    }
}
