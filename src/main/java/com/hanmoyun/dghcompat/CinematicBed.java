package com.hanmoyun.dghcompat;

import com.lastimp.dgh.common.block.OperatingBedBlock;
import com.lastimp.dgh.common.client.gui.screen.HealthScreen;

import dev.dyslexic.cinematic.api.client.AddonScenes;
import dev.dyslexic.cinematic.client.Scene;
import dev.dyslexic.cinematic.station.StationKind;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Loaded only when Cinematic Interactions is present. */
final class CinematicBed {
    static void setup() {
        AddonScenes.register(BedInteraction.BED,
                (pos, state, player, side) -> new TreatmentScene(pos, side));
        BedToolPackets.display = state -> {
            var scene = Scene.station(TreatmentScene.class);
            if (scene != null) scene.receiveTools(state);
        };
    }

    static void open(BlockPos pos, int menuId) {
        var client = Minecraft.getInstance();
        if (client.player == null
                || client.level == null
                || !(client.level.getBlockState(pos).getBlock() instanceof OperatingBedBlock)
                || !(client.screen instanceof HealthScreen<?> screen)
                || client.player.containerMenu != screen.getMenu()
                || screen.getMenu().containerId != menuId) return;
        if (Scene.beginClientOnly(pos, StationKind.ADDON)) {
            // The native screen registered this callback in init; setScreen(null) does not call
            // onClose.
            com.lastimp.dgh.api.client.DGH_ClientAPI.endCallingDataFromServer(
                    screen.getMenu().targetEntity, java.util.List.of("update_screen"));
            client.setScreen(null);
        }
    }
}
