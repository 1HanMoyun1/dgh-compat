package com.hanmoyun.dghcompat.integration;

import com.hanmoyun.dghcompat.StasisPatients;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A sealed, living NeoSync shell. Keep its original item components across storage and transport. */
public final class PackedCloneEntity extends PathfinderMob {
    private ItemStack bag = ItemStack.EMPTY;

    public PackedCloneEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setNoAi(true);
        setPersistenceRequired();
        setInvulnerable(true);
        setSilent(true);
        StasisPatients.setVisual(this, true);
    }

    void storeBag(ItemStack held) {
        bag = held.copyWithCount(1);
        setCustomName(bag.getHoverName());
    }

    public boolean collect(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() || !player.getItemInHand(hand).isEmpty()) return false;
        if (!level().isClientSide() && !isRemoved() && !bag.isEmpty() && !player.isSpectator()
                && player.mayBuild() && player.canInteractWithEntity(this, 0)) {
            player.setItemInHand(hand, bag);
            bag = ItemStack.EMPTY;
            discard();
        }
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!bag.isEmpty()) tag.put("CloneBag", bag.save(registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        bag = ItemStack.parseOptional(registryAccess(), tag.getCompound("CloneBag"));
    }
}
