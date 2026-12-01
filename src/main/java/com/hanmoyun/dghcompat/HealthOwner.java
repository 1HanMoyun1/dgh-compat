package com.hanmoyun.dghcompat;

import net.minecraft.world.entity.LivingEntity;

public interface HealthOwner {
    LivingEntity dghcompat$owner();

    void dghcompat$bindOwner(LivingEntity entity);
}
