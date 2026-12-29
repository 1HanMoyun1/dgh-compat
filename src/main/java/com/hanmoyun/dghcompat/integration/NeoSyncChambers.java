package com.hanmoyun.dghcompat.integration;

import net.minecraft.resources.ResourceLocation;

/** NeoSync 1.7.11 variants with the same bottom-half shell serializer and sync callback. */
public final class NeoSyncChambers {
    private NeoSyncChambers() {}

    public static boolean supports(ResourceLocation id) {
        if (!id.getNamespace().equals("neosync")) return false;
        return switch (id.getPath()) {
            case "shell_constructor", "shell_storage", "manual_shell_storage",
                    "zero_point_shell_constructor", "zero_point_shell_storage" -> true;
            default -> false;
        };
    }
}
