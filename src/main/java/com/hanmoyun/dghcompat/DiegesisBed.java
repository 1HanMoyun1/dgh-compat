package com.hanmoyun.dghcompat;

import com.lastimp.dgh.common.client.gui.screen.HealthScreen;
import com.lastimp.dgh.common.enums.BodyComponents;
import com.lastimp.dgh.common.menu.HealthMenu;
import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.station.MenuBinding;
import com.pockyl.diegesis.api.station.StationType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Client only. Diegesis observes the bridge's consumed block use and takes the matching DGH menu. */
final class DiegesisBed implements StationBehavior {
    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(CompatMod.ID, "operating_bed");
    private static StationType station;
    private static DiegesisBed active;
    private BedOverlay overlay;
    private BlockPos head;
    private int menuId;
    private int waiting;
    private boolean confirmed;

    static void setup() {
        station = StationType.builder(ID)
                .blocks(BuiltInRegistries.BLOCK.get(BedInteraction.BED))
                .orientation(StationType.Orientation.BLOCK)
                .anchor((level, pos, state) -> BedInteraction.head(pos, state))
                .openWhen((player, pos, state) -> !player.isShiftKeyDown()
                        && BedSceneClient.selected() == BedInterface.DIEGESIS
                        && BedSceneClient.hasBedChannel())
                .menu(MenuBinding.named(ResourceLocation.fromNamespaceAndPath("dgh", "health_menu")).build())
                .register();
        DiegesisClient.registerBehavior(ID, view -> new DiegesisBed());
        var previous = BedToolPackets.display;
        BedToolPackets.display = state -> {
            var scene = active;
            if (scene != null && scene.confirmed && scene.menuId == state.menu() && scene.overlay != null)
                scene.overlay.receive(state.data());
            else previous.accept(state);
        };
    }

    static void prepare(BlockPos pos) {
        // beta.37 uses this same short-lived claim when another mod consumes a block click.
        if (!DiegesisClient.isFocused())
            com.pockyl.diegesis.impl.client.menu.MenuSession.get().claimed(station, pos);
    }

    @Override
    public void onMenuOpened(StationView view) {
        if (view.menu() == null || !(view.menu().handle() instanceof HealthMenu menu)) return;
        head = view.pos().immutable();
        menuId = menu.containerId;
        confirmed = false;
        waiting = 0;
        active = this;
    }

    // A transport click may have consumed the use without opening a bed. Never act on an
    // unrelated health menu caught in the library's short window after that click.
    static void confirm(BlockPos pos, int id) {
        var scene = active;
        if (scene != null && scene.menuId == id && pos.equals(scene.head)) {
            scene.waiting = 0;
            scene.confirmed = true;
        }
    }

    @Override
    public void tick(StationView view) {
        if (active != this) return;
        if (!confirmed) {
            if (++waiting == 10) showNative(view);
            return;
        }
        if (!view.isFocused()) return;
        if (overlay == null) {
            overlay = new BedOverlay(view, menuId, part -> treat(view, part.name()));
            view.showOverlay(overlay);
        }
        overlay.tick();
        if (waiting++ % 10 == 0) overlay.refresh();
    }

    @Override
    public void onClose(StationView view) {
        if (active == this) active = null;
        overlay = null;
        confirmed = false;
    }

    private void showNative(StationView view) {
        var player = Minecraft.getInstance().player;
        var access = view.menu();
        if (player != null && access != null && access.handle() instanceof HealthMenu menu
                && player.containerMenu == menu && menu.containerId == menuId) {
            access.showScreen(ignored -> new HealthScreen<>(menu, player.getInventory(),
                    Component.translatable("key.dgh.health_menu")));
        }
    }

    @Override
    public boolean onKey(StationView view, int keyCode, int scanCode, int modifiers) {
        if (!confirmed || keyCode != GLFW.GLFW_KEY_H) return false;
        showNative(view);
        return true;
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Hover hover && overlay != null) overlay.hover(hover.node());
        if (event instanceof SceneEvent.Click click && click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
            treat(view, click.node());
    }

    @Override
    public boolean onItemClick(StationView view, String node, ItemStack stack, int button, boolean shift) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return false;
        return treat(view, node);
    }

    private boolean treat(StationView view, String node) {
        var player = Minecraft.getInstance().player;
        var access = view.menu();
        if (!confirmed || player == null || access == null || !(access.handle() instanceof HealthMenu menu)
                || menu != player.containerMenu || menu.containerId != menuId) return false;
        for (var part : BodyComponents.VISIBLE_BODIES) {
            if (!part.name().equalsIgnoreCase(node)) continue;
            if (overlay == null) return true;
            var stack = menu.getCarried().isEmpty() ? player.getMainHandItem() : menu.getCarried();
            boolean inspect = stack.isEmpty() || stack.is(BedToolPackets.scanner(BedToolPackets.HEALTH))
                    || stack.is(BedToolPackets.scanner(BedToolPackets.BLOOD));
            overlay.select(part, inspect);
            if (inspect) {
                overlay.refresh();
                if (overlay.hasBook())
                    PacketDistributor.sendToServer(new CaseBookPackets.Action(head, menuId, part.ordinal()));
            } else {
                PacketDistributor.sendToServer(new BedPackets.Treat(menuId, part.ordinal()));
            }
            return true;
        }
        return false;
    }
}
