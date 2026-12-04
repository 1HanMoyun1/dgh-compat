package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.client.CorpseVisuals;
import com.hanmoyun.dghcompat.corpse.CorpseEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.raiiiden.ragdollified.client.ClientRagdollRenderer", remap = false)
abstract class NativeCorpseSkinMixin {
    @ModifyExpressionValue(method = "renderPlayerRagdoll", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdollRenderer;findPlayerEntity(Ljava/util/UUID;)Lnet/minecraft/client/player/AbstractClientPlayer;"))
    private static AbstractClientPlayer corpsePlayer(AbstractClientPlayer original, @Local(argsOnly = true) ClientRagdoll body) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(body.getOriginalEntityId()) instanceof CorpseEntity corpse
                && CorpseVisuals.get(corpse) instanceof AbstractClientPlayer visual) return visual;
        return original;
    }

}
