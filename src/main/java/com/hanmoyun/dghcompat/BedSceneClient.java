package com.hanmoyun.dghcompat;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = CompatMod.ID, value = Dist.CLIENT)
public final class BedSceneClient {
    private BedSceneClient() {}

    private static boolean cinematic;
    private static boolean diegesis;

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            cinematic = ModList.get().isLoaded("cinematic");
            diegesis = ModList.get().isLoaded("diegesis");
            if (cinematic) CinematicBed.setup();
            if (diegesis) DiegesisBed.setup();
            BedInteraction.openScene = (pos, menuId) -> {
                var selected = selected();
                if (menuId == BedPackets.Open.PREPARE) {
                    if (selected == BedInterface.DIEGESIS) DiegesisBed.prepare(pos);
                    return;
                }
                if (selected == BedInterface.CINEMATIC) CinematicBed.open(pos, menuId);
                else if (selected == BedInterface.DIEGESIS) DiegesisBed.confirm(pos, menuId);
            };
            BedInteraction.clientPose = packet -> {
                var level = Minecraft.getInstance().level;
                if (level != null && level.getEntity(packet.entityId())
                        instanceof net.minecraft.world.entity.player.Player player) {
                    BedPose.set(player, packet.lying() ? packet.bed() : null);
                }
            };
        });
    }

    static BedInterface selected() {
        return BedPreferences.preferred().resolve(cinematic, diegesis);
    }

    static boolean canRequest() {
        return selected() != null && hasBedChannel();
    }

    static boolean hasBedChannel() {
        var connection = Minecraft.getInstance().getConnection();
        return connection != null
                && connection.hasChannel(BedPackets.Request.TYPE);
    }

    static void request(BlockPos pos) {
        PacketDistributor.sendToServer(new BedPackets.Request(pos));
    }
}
