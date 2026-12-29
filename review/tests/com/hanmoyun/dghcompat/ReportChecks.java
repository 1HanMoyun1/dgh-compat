package com.hanmoyun.dghcompat;

import net.minecraft.nbt.CompoundTag;

public final class ReportChecks {
    public static void run() {
        var sync = new BedReportSync();
        var state = new CompoundTag();
        state.putBoolean("detailed", true);
        int packets = 0;
        for (long tick = 0; tick < 200; tick += 10) {
            if (!sync.poll(tick) || sync.poll(tick + 1)) throw new AssertionError("Poll throttle");
            if (sync.shouldSend(tick, state.copy())) packets++;
        }
        if (packets != 2) throw new AssertionError("Unexpected reports per 10 seconds: " + packets);
        var visual = new CompoundTag();
        visual.putBoolean("detailed", false);
        if (!sync.shouldSend(194, visual) || sync.shouldSend(195, visual.copy()))
            throw new AssertionError("Scanner removal must send immediately, once");
        sync.invalidate();
        if (!sync.shouldSend(196, visual) || !new BedReportSync().shouldSend(197, visual))
            throw new AssertionError("Tool or patient change needs a complete report");
        System.out.println("PASS 20 steady polls, 2 full responses, scanner removal, tool refresh and new session");
    }
}
