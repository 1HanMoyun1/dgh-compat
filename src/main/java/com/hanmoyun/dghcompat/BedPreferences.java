package com.hanmoyun.dghcompat;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class BedPreferences {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.EnumValue<BedInterface> PREFERRED = BUILDER
            .comment("Operating bed interface when Cinematic Interactions and Diegesis are both installed.")
            .defineEnum("priority.operatingBed", BedInterface.CINEMATIC);
    static final ModConfigSpec SPEC = BUILDER.build();

    private BedPreferences() {}

    public static BedInterface preferred() {
        return SPEC.isLoaded() ? PREFERRED.get() : BedInterface.CINEMATIC;
    }

    public static void save(BedInterface value) {
        if (SPEC.isLoaded() && value != PREFERRED.get()) {
            PREFERRED.set(value);
            SPEC.save();
        }
    }
}
