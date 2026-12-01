package com.hanmoyun.dghcompat.integration;

import com.hanmoyun.dghcompat.StasisGeometry;
import com.hanmoyun.dghcompat.corpse.Corpses;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import com.hanmoyun.dghcompat.CompatMod;
import com.hanmoyun.dghcompat.mixin.NeoSyncChamberAccess;
import com.lastimp.dgh.common.entry.register.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NeoSyncBags {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CompatMod.ID);
    private static final DeferredItem<Item> PACKED = ITEMS.registerSimpleItem(
            "packed_clone", new Item.Properties().stacksTo(1));
    private static final String SHELL = "shell";

    private NeoSyncBags() {}

    public static boolean complete(CompoundTag shell) {
        return shell.hasUUID("uuid") && shell.hasUUID("ownerUuid") && shell.getFloat("progress") >= 1.0F;
    }

    private static void placeOnGround(PlayerInteractEvent.RightClickBlock event, ItemStack bag) {
        if (event.getFace() != Direction.UP) return;
        var level = event.getLevel();
        var player = event.getEntity();
        var hit = event.getHitVec().getLocation();
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (player.isSpectator() || !level.mayInteract(player, event.getPos())
                || !player.mayUseItemAt(event.getPos(), event.getFace(), bag)
                || !complete(bag.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(SHELL))) return;
        var shape = StasisGeometry.bounds(hit.x, hit.y, hit.z, 180 - player.getYRot(), false);
        var support = new AABB(hit.x - 0.05, hit.y - 0.02, hit.z - 0.05,
                hit.x + 0.05, hit.y, hit.z + 0.05);
        if (hit.y < level.getMinBuildHeight() || shape.maxY > level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(BlockPos.containing(shape.minX, hit.y, shape.minZ))
                || !level.getWorldBorder().isWithinBounds(BlockPos.containing(shape.maxX - 1e-7, hit.y, shape.maxZ - 1e-7))
                || !level.getBlockCollisions(null, support).iterator().hasNext()
                || !level.noCollision(shape) || !level.getEntities((net.minecraft.world.entity.Entity) null, shape, net.minecraft.world.entity.Entity::isPickable).isEmpty()) return;
        if (!level.isClientSide()) {
            var clone = Corpses.PACKED_CLONE.get().create(level);
            if (clone == null) return;
            clone.moveTo(hit.x, hit.y, hit.z, player.getYRot(), 0);
            clone.storeBag(bag);
            if (!level.addFreshEntity(clone)) return;
            bag.shrink(1);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
    }

    public static void use(PlayerInteractEvent.RightClickBlock event) {
        var held = event.getItemStack();
        boolean packing = held.is(ModItems.STASIS_BAG.get());
        if ((!packing && !held.is(PACKED)) || event.getUseBlock() == TriState.FALSE
                || event.getUseItem() == TriState.FALSE) return;
        var level = event.getLevel();
        var pos = event.getPos();
        var state = level.getBlockState(pos);
        var block = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!block.getNamespace().equals("neosync")
                || !(block.getPath().equals("shell_constructor") || block.getPath().equals("shell_storage"))
                || !state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            if (!packing) placeOnGround(event, held);
            return;
        }
        if (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) pos = pos.below();
        var chamber = level.getBlockEntity(pos);
        if (!(chamber instanceof NeoSyncChamberAccess access) || !level.getBlockState(pos).is(state.getBlock())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        if (level.isClientSide()) return;
        var player = event.getEntity();
        if (player.isSpectator() || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, event.getFace(), held)) return;

        // NeoSync's own serializer supplies registry context for inventory and extension components.
        var stateData = chamber.saveCustomOnly(level.registryAccess());
        CompoundTag shell;
        ItemStack result;
        if (packing) {
            shell = stateData.getCompound(SHELL);
            if (!complete(shell)) {
                player.displayClientMessage(Component.translatable("dghcompat.clone.incomplete"), true);
                return;
            }
            result = PACKED.toStack();
            var contents = new CompoundTag();
            contents.put(SHELL, shell.copy());
            result.set(DataComponents.CUSTOM_DATA, CustomData.of(contents));
            result.set(DataComponents.CUSTOM_NAME, Component.translatable("dghcompat.clone.named", shell.getString("ownerName")));
            stateData.remove(SHELL);
        } else {
            if (stateData.contains(SHELL)) {
                player.displayClientMessage(Component.translatable("dghcompat.clone.occupied"), true);
                return;
            }
            shell = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(SHELL);
            if (!complete(shell)) return;
            shell.putString("world", level.dimension().location().toString());
            stateData.put(SHELL, shell);
            result = new ItemStack(ModItems.STASIS_BAG.get());
        }
        chamber.loadCustomOnly(stateData, level.registryAccess());
        access.dghcompat$syncShell(level, pos, chamber.getBlockState());
        chamber.setChanged();
        if (held.getCount() == 1) player.setItemInHand(event.getHand(), result);
        else {
            held.shrink(1);
            player.getInventory().placeItemBackInInventory(result);
        }
    }
}
