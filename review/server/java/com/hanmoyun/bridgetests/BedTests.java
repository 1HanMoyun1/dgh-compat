package com.hanmoyun.bridgetests;

import com.lastimp.dgh.common.capability.HealthCapability;
import com.lastimp.dgh.common.capability.bodyPart.base.BodyCondition;
import com.lastimp.dgh.common.entry.register.ModBlocks;
import com.lastimp.dgh.common.entry.register.ModItems;
import com.lastimp.dgh.common.enums.BodyComponents;
import com.lastimp.dgh.common.menu.HealthMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@Mod("bridge_tests")
@GameTestHolder("minecraft")
@PrefixGameTestTemplate(false)
public final class BedTests {
    @GameTest(template = "bastion/mobs/empty")
    public static void sleep(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var pos = test.absolutePos(BlockPos.ZERO.above());
        var state = ModBlocks.OPERATING_BED_BLOCK.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.BedBlock.PART,
                        net.minecraft.world.level.block.state.properties.BedPart.HEAD);
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        var result = state.useWithoutItem(test.getLevel(), player, hit);
        test.assertTrue(result == InteractionResult.CONSUME && !player.isSleeping(), "Bed allowed sleep");
        test.succeed();
    }

    @GameTest(template = "bastion/mobs/empty")
    public static void scanners(GameTestHelper test) throws ReflectiveOperationException {
        var doctor = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(test.getLevel());
        var inv = doctor.getInventory();
        inv.clearContent();
        HealthCapability.getAndApply(doctor, health -> {
            health.getComponent(BodyComponents.HEAD).setConditionValue(BodyCondition.OPEN_WOUND, 1f);
            health.getComponent(BodyComponents.BLOOD).setConditionValue(BodyCondition.BLOOD_LOSS, 0.5f);
        });
        var examine = Class.forName("com.hanmoyun.dghcompat.BedReport").getDeclaredMethod(
                "examine", ServerPlayer.class, LivingEntity.class);
        examine.setAccessible(true);
        for (int mask : new int[] {0, 1, 3, 2, 0}) {
            boolean detailed = (mask & 1) != 0;
            boolean blood = (mask & 2) != 0;
            inv.setItem(10, detailed ? new ItemStack(ModItems.HEALTH_SCANNER.get()) : ItemStack.EMPTY);
            inv.setItem(11, blood ? new ItemStack(ModItems.BLOOD_SCANNER.get()) : ItemStack.EMPTY);
            var report = (CompoundTag) examine.invoke(null, doctor, doctor);
            test.assertTrue(report.getBoolean("detailed") == detailed, "Health scanner mask " + mask);
            test.assertTrue(report.contains("blood") == blood, "Blood scanner mask " + mask);
            if (blood) test.assertTrue(report.getCompound("blood").contains(BodyCondition.BLOOD_LOSS.toString()),
                    "Missing blood loss");
            for (var part : BodyComponents.VISIBLE_BODIES)
                test.assertTrue(report.contains(part.name()), "Missing " + part);
            var head = report.getCompound("HEAD");
            test.assertTrue(head.contains(BodyCondition.OPEN_WOUND.toString()) == detailed, "Detail mask " + mask);
            test.assertTrue(head.contains("dghcompat.bed.sign.wound") != detailed, "Visual mask " + mask);
        }
        HealthCapability.getAndApply(doctor, health -> {
            health.getComponent(BodyComponents.HEAD).setConditionValue(BodyCondition.OPEN_WOUND, 0f);
        });
        var after = (CompoundTag) examine.invoke(null, doctor, doctor);
        test.assertTrue(!after.getCompound("HEAD").contains("dghcompat.bed.sign.wound"), "Stale wound");
        test.succeed();
    }

    @SuppressWarnings("unchecked")
    @GameTest(template = "bastion/mobs/empty")
    public static void bedside(GameTestHelper test) throws ReflectiveOperationException {
        var level = test.getLevel();
        var doctor = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var pos = test.absolutePos(BlockPos.ZERO.above());
        var bed = ModBlocks.OPERATING_BED_BLOCK.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.BedBlock.PART,
                        net.minecraft.world.level.block.state.properties.BedPart.HEAD);
        level.setBlock(pos, bed, 2);
        doctor.setPos(pos.getCenter());
        doctor.getInventory().clearContent();
        var patient = test.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.VILLAGER, 0, 1, 0);
        var transport = Class.forName("com.hanmoyun.dghcompat.PatientTransport");
        var dock = transport.getMethod("dock", ServerPlayer.class, LivingEntity.class, BlockPos.class);
        test.assertTrue((boolean) dock.invoke(null, doctor, patient, pos), "Cannot dock patient");

        // Simulate the menu registration normally performed after the client handshake.
        var menu = new HealthMenu(7, doctor.getInventory(), patient.getUUID(), false);
        var bridge = Class.forName("com.hanmoyun.dghcompat.BedInteraction");
        var field = bridge.getDeclaredField("BED_MENUS");
        field.setAccessible(true);
        var beds = (java.util.Map<HealthMenu, BlockPos>) field.get(null);
        var active = bridge.getDeclaredMethod("activePatient", ServerPlayer.class, int.class);
        active.setAccessible(true);
        // NeoForge checks registered payload channels on the listener even when no peer is attached.
        var channel = new io.netty.channel.embedded.EmbeddedChannel(doctor.connection.getConnection());
        doctor.containerMenu = menu;
        beds.put(menu, pos);
        try {
            test.assertTrue(active.invoke(null, doctor, 7) == patient, "Wrong patient");
            test.assertTrue(active.invoke(null, doctor, 6) == null, "Accepted stale menu");
            var tools = Class.forName("com.hanmoyun.dghcompat.BedToolPackets");
            var action = Class.forName(tools.getName() + "$Action");
            var request = action.getDeclaredConstructor(int.class, int.class, boolean.class);
            request.setAccessible(true);
            var handle = tools.getDeclaredMethod("handle", ServerPlayer.class, action);
            handle.setAccessible(true);
            for (int i = 0; i < 2; i++) {
                var item = i == 0 ? ModItems.OXYGEN_MASK.get() : ModItems.AUTOPULSE.get();
                menu.setCarried(new ItemStack(item));
                handle.invoke(null, doctor, request.newInstance(7, i, false));
                test.assertTrue(menu.getCarried().isEmpty() && menu.getSlot(45 + i).getItem().is(item),
                        "Could not attach device " + i);
                handle.invoke(null, doctor, request.newInstance(7, i, true));
                test.assertTrue(!menu.getSlot(45 + i).hasItem() && doctor.getInventory().countItem(item) == 1,
                        "Incorrect device count after removal " + i);
            }
            var book = net.minecraft.world.item.Items.WRITABLE_BOOK;
            menu.setCarried(new ItemStack(book));
            handle.invoke(null, doctor, request.newInstance(7, 2, false));
            test.assertTrue(menu.getCarried().isEmpty(), "Chart not placed");
            handle.invoke(null, doctor, request.newInstance(7, 2, true));
            test.assertTrue(doctor.getInventory().countItem(book) == 1, "Chart not returned");
            patient.stopRiding();
            test.assertTrue(active.invoke(null, doctor, 7) == null, "Accepted undocked patient");
        } finally {
            channel.finishAndReleaseAll();
            beds.remove(menu);
            doctor.containerMenu = doctor.inventoryMenu;
            doctor.getInventory().clearContent();
        }
        test.succeed();
    }
}
