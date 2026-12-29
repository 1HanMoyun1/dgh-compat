package com.hanmoyun.dghcompat.review;

import com.hanmoyun.dghcompat.integration.NeoSyncChambers;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/** Inspect the real optional mod classes without loading Minecraft or initializing a client. */
final class IntegrationChecks {
    private static final String NEO = "com/breakinblocks/neosync/common/block/entity/";
    private static final String BASE = NEO + "AbstractShellContainerBlockEntity";
    private static final String CARRY = "tschipp/carryon/";

    static void run() throws Exception {
        String player = "Lnet/minecraft/world/entity/player/Player;";
        String server = "Lnet/minecraft/server/level/ServerPlayer;";
        String entity = "Lnet/minecraft/world/entity/Entity;";
        String pose = "Lcom/mojang/blaze3d/vertex/PoseStack;";
        methods(CARRY + "common/carry/PickupHandler", true, "canCarryGeneral(" + server + ")Z",
                "tryPickupEntity(" + server + entity + "Ljava/util/function/Function;)Z");
        methods(CARRY + "client/render/CarryRenderHelper", true,
                "applyEntityTransformations(" + player + "F" + pose + entity + ")V");
        methods(CARRY + "client/render/CarriedObjectRender", true,
                "drawFirstPersonEntity(" + player + "Lnet/minecraft/client/renderer/MultiBufferSource;" + pose + "IF)V");
        methods(BASE, false, "checkShellState(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;"
                + "Lnet/minecraft/world/level/block/state/BlockState;)V");
        var chambers = Map.of("shell_constructor", "ShellConstructor",
                "shell_storage", "ShellStorage", "manual_shell_storage", "ManualShellStorage",
                "zero_point_shell_constructor", "ZeroPointShellConstructor",
                "zero_point_shell_storage", "ZeroPointShellStorage");
        for (var entry : chambers.entrySet()) {
            String name = entry.getKey();
            var id = ResourceLocation.fromNamespaceAndPath("neosync", name);
            if (!NeoSyncChambers.supports(id)
                    || IntegrationChecks.class.getResource("/assets/neosync/blockstates/" + name + ".json") == null)
                throw new AssertionError("Unrecognized NeoSync chamber " + id);
            String type = NEO + entry.getValue() + "BlockEntity";
            while (type.startsWith(NEO) && !type.equals(BASE)) type = read(type).getSuperName();
            if (!type.equals(BASE)) throw new AssertionError("Not a shell container " + id);
        }
        if (NeoSyncChambers.supports(ResourceLocation.parse("other:shell_storage"))
                || NeoSyncChambers.supports(ResourceLocation.parse("neosync:treadmill")))
            throw new AssertionError("Unrelated block intercepted");
        var metadata = java.nio.file.Files.readString(java.nio.file.Path.of(
                "src/main/resources/META-INF/neoforge.mods.toml"));
        if (metadata.matches("(?s).*modId\\s*=\\s*[\"']zarith[\"'].*"))
            throw new AssertionError("Zarith dependency belongs to Ragdollified");
        System.out.println("PASS Carry On pickup and render hooks, five NeoSync chambers, Zarith dependency ownership");
    }

    private static ClassReader read(String owner) throws Exception {
        try (var in = IntegrationChecks.class.getResourceAsStream("/" + owner + ".class")) {
            if (in == null) throw new AssertionError("Missing dependency " + owner);
            return new ClassReader(in);
        }
    }

    private static void methods(String owner, boolean isStatic, String... required) throws Exception {
        Set<String> missing = new HashSet<>(List.of(required));
        read(owner).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override public MethodVisitor visitMethod(int flags, String name, String desc, String signature,
                    String[] exceptions) {
                if (((flags & Opcodes.ACC_STATIC) != 0) == isStatic) missing.remove(name + desc);
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        if (!missing.isEmpty()) throw new AssertionError(owner + " missing " + missing);
    }
}
