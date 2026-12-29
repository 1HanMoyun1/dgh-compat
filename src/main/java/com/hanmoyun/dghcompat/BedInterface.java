package com.hanmoyun.dghcompat;

/** Only the two real preferences are persisted. No installed renderer means native DGH. */
public enum BedInterface {
    CINEMATIC("Cinematic Interactions"),
    DIEGESIS("Diegesis");

    public final String label;

    BedInterface(String label) {
        this.label = label;
    }

    public BedInterface resolve(boolean cinematic, boolean diegesis) {
        if (cinematic && diegesis) return this;
        if (cinematic) return CINEMATIC;
        return diegesis ? DIEGESIS : null;
    }
}
