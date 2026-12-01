package com.hanmoyun.dghcompat.mixin;

import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** DGH 1.3.3.20 registers its own screen, but its unloaded-config notice uses literal Chinese. */
@Pseudo
@Mixin(targets = "com.lastimp.dgh.compact.clothAPI.ClothConfigScreen", remap = false)
abstract class DghConfigMessageMixin {
    @ModifyArg(method = "create", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"),
            index = 0, require = 0)
    private static String localizeNotice(String text) {
        return "配置尚未加载，请进入世界后再打开。".equals(text)
                ? Component.translatable("dgh.config.not_loaded").getString() : text;
    }
}
