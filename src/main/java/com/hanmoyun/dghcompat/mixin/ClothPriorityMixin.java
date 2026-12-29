package com.hanmoyun.dghcompat.mixin;

import com.hanmoyun.dghcompat.BedInterface;
import com.hanmoyun.dghcompat.BedPreferences;
import com.llamalad7.mixinextras.sugar.Local;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Append to DGH's existing builder without replacing its factory or save callback. */
@Mixin(targets = "com.lastimp.dgh.compact.clothAPI.ClothConfigScreen", remap = false)
abstract class ClothPriorityMixin {
    @Inject(method = "create", at = @At(value = "INVOKE",
            target = "Lme/shedaniel/clothconfig2/api/ConfigBuilder;build()Lnet/minecraft/client/gui/screens/Screen;"))
    private static void dghcompat$priority(Screen parent, CallbackInfoReturnable<Screen> result,
            @Local(ordinal = 0) ConfigBuilder builder) {
        var tab = builder.getOrCreateCategory(Component.translatable("dghcompat.priority"));
        var entries = builder.entryBuilder();
        tab.addEntry(entries.startEnumSelector(Component.translatable("dghcompat.priority.bed"),
                        BedInterface.class, BedPreferences.preferred())
                .setDefaultValue(BedInterface.CINEMATIC)
                .setEnumNameProvider(value -> Component.literal(((BedInterface) value).label))
                .setTooltip(Component.translatable("dghcompat.priority.tip"))
                .setSaveConsumer(BedPreferences::save)
                .build());
        tab.addEntry(entries.startTextDescription(Component.translatable("dghcompat.priority.help")).build());
    }
}
