package com.hanmoyun.dghcompat.client;

import com.hanmoyun.dghcompat.integration.PackedCloneEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

final class PackedCloneRenderer extends EntityRenderer<PackedCloneEntity> {
    PackedCloneRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PackedCloneEntity clone, float yaw, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int light) {
        StasisBagRenderer.renderBag(clone, pose, buffers, light);
        super.render(clone, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(PackedCloneEntity clone) {
        return StasisBagRenderer.texture(false);
    }
}
