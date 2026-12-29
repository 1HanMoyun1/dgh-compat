package com.hanmoyun.dghcompat;

import net.minecraft.nbt.CompoundTag;

/** Per-menu state only. The last tag belongs to this menu and is never mutated after sending. */
final class BedReportSync {
    private static final int MIN_INTERVAL = 4;
    private static final int HEARTBEAT = 100;
    private long nextPoll;
    private long resendAt;
    private CompoundTag lastSent;

    boolean poll(long tick) {
        if (tick < nextPoll) return false;
        nextPoll = tick + MIN_INTERVAL;
        return true;
    }

    boolean shouldSend(long tick, CompoundTag current) {
        if (tick < resendAt && current.equals(lastSent)) return false;
        lastSent = current;
        resendAt = tick + HEARTBEAT;
        return true;
    }

    // A tool action sends a partial update. The next snapshot must reconcile it.
    void invalidate() {
        lastSent = null;
    }
}
