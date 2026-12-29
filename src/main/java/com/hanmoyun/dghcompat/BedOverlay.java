package com.hanmoyun.dghcompat;

import com.lastimp.dgh.common.entry.register.ModItems;
import com.lastimp.dgh.common.enums.BodyComponents;
import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.ScreenOverlay;
import com.pockyl.diegesis.api.client.StationView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static com.lastimp.dgh.common.enums.BodyComponents.*;

/** GUI-pixel hit boxes sit beside the scene. Only cards and tools take the mouse. */
final class BedOverlay implements ScreenOverlay {
    private record Anchor(BodyComponents part, float x, float z) {}
    private static final Anchor[] ANCHORS = {
            new Anchor(HEAD, 8, 2), new Anchor(TORSO, 8, 11),
            new Anchor(RIGHT_ARM, 2, 11.6f), new Anchor(LEFT_ARM, 14, 11.6f),
            new Anchor(RIGHT_LEG, 6, 23.6f), new Anchor(LEFT_LEG, 10, 23.6f)
    };
    private static final int MINT = 0xff72dfcb, AMBER = 0xffffbd76, WHITE = 0xffedf6fc;
    private static final int SLOT = 24, BLOOD_ROW = 11;
    private final Minecraft mc = Minecraft.getInstance();
    private final StationView view;
    private final int menu;
    private final Consumer<BodyComponents> use;
    private final EnumMap<BodyComponents, List<Component>> symptoms = new EnumMap<>(BodyComponents.class);
    private final ItemStack[] icons = {
            new ItemStack(ModItems.OXYGEN_MASK.get()), new ItemStack(ModItems.AUTOPULSE.get()),
            new ItemStack(Items.WRITABLE_BOOK), new ItemStack(BedToolPackets.scanner(3)),
            new ItemStack(BedToolPackets.scanner(4))
    };
    private final boolean[] installed = new boolean[5];
    private List<Component> blood = List.of();
    private BodyComponents selected;
    private String hover;
    private Component message;
    private int ttl, page;
    private int width, height, card, row, toolsX, toolsY;
    private boolean drawerOpen;

    BedOverlay(StationView view, int menu, Consumer<BodyComponents> use) {
        this.view = view;
        this.menu = menu;
        this.use = use;
    }

    void refresh() {
        PacketDistributor.sendToServer(new BedToolPackets.Action(menu, BedToolPackets.REPORT, false));
    }

    private static List<Component> lines(CompoundTag values, boolean detailed) {
        var lines = new ArrayList<Component>();
        for (var key : values.getAllKeys().stream().sorted().toList()) {
            var label = Component.translatable(key);
            if (detailed) label.append(String.format(Locale.ROOT, " %.2f", values.getFloat(key)));
            lines.add(label);
        }
        return lines;
    }

    void receive(CompoundTag data) {
        if (data.contains("result")) {
            tell(Component.translatable(data.getString("result")));
            refresh();
            return;
        }
        if (data.contains("report")) {
            var report = data.getCompound("report");
            installed[3] = report.getBoolean("detailed");
            installed[4] = report.contains("blood");
            for (var anchor : ANCHORS) {
                var part = anchor.part();
                symptoms.put(part, lines(report.getCompound(part.name()), installed[3]));
            }
            blood = lines(report.getCompound("blood"), true);
            if (blood.isEmpty() && installed[4])
                blood = List.of(Component.translatable("dghcompat.tools.blood_normal"));
            page = Math.floorMod(page, Math.max(1, blood.size()));
        }
        int tool = data.contains("tool") ? data.getInt("tool") : -1;
        boolean changed = false;
        for (int i = 0; i < 3; i++) {
            String key = switch (i) {
                case 0 -> "oxygen";
                case 1 -> "pulse";
                default -> "book";
            };
            boolean present = data.contains(key);
            if (i < 2 && (present || installed[i]) && mc.level != null) {
                var actual = ItemStack.parseOptional(mc.level.registryAccess(), data.getCompound(key));
                icons[i] = actual.isEmpty() ? new ItemStack(i == 0 ? ModItems.OXYGEN_MASK.get()
                        : ModItems.AUTOPULSE.get()) : actual;
            }
            if (tool == i) changed = installed[i] != present;
            installed[i] = present;
        }
        if (tool >= 0 && tool < 3)
            tell(Component.translatable(!changed ? "dghcompat.bed.unchanged"
                    : installed[tool] ? "dghcompat.bed.attached" : "dghcompat.bed.removed",
                    Component.translatable("dghcompat.tools.short_" + tool)));
    }

    boolean hasBook() { return installed[2]; }
    void tick() { if (ttl > 0) ttl--; }
    void hover(String node) { hover = node; }

    private void tell(Component text) {
        message = text;
        ttl = 42;
    }

    private void click() {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.1f));
    }

    void select(BodyComponents part, boolean inspect) {
        click();
        selected = part;
        tell(Component.translatable(inspect ? "dghcompat.bed.inspect" : "dghcompat.bed.applying",
                PartNames.name(part)));
    }

    @Override public boolean beside() { return true; }
    @Override public boolean contains(double x, double y) { return hit(x, y) >= 0; }

    private int cardX(int i) { return i % 2 == 0 ? 6 : width - card - 6; }
    private int cardY(int i) { return 18 + row * (i / 2) + (row - 36) / 2; }

    private int hit(double x, double y) {
        if (width == 0) return -1;
        if (x >= toolsX && x < toolsX + SLOT * 5 && y >= toolsY && y < toolsY + SLOT)
            return 6 + (int) (x - toolsX) / SLOT;
        if (!blood.isEmpty() && y >= 2 && y < 16 && Math.abs(x - width / 2) <= width / 3)
            return BLOOD_ROW;
        for (int i = 0; i < ANCHORS.length; i++) {
            if (drawerOpen && i % 2 == 1) continue;
            if (x >= cardX(i) && x < cardX(i) + card && y >= cardY(i) && y < cardY(i) + 36) return i;
        }
        return -1;
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        int hit = hit(x, y);
        if (hit < 0 || button > 1) return true;
        if (hit < 6) {
            var part = ANCHORS[hit].part();
            if (button == 1) use.accept(part);
            else select(part, true);
        } else {
            click();
            int tool = hit - 6;
            if (hit == BLOOD_ROW || tool == BedToolPackets.BLOOD && installed[4]) {
                turn(button == 0 ? 1 : -1);
            } else if (tool >= BedToolPackets.HEALTH) {
                refresh();
                tell(Component.translatable(installed[tool] ? "dghcompat.panel.precise"
                        : "dghcompat.tools.missing_scanner"));
            } else {
                PacketDistributor.sendToServer(new BedToolPackets.Action(menu, tool, button == 1));
            }
        }
        return true;
    }

    private void turn(int step) {
        if (!blood.isEmpty()) page = Math.floorMod(page + step, blood.size());
    }

    @Override public void mouseScrolled(double x, double y, double amount) {
        if (hit(x, y) == BLOOD_ROW) turn(amount > 0 ? -1 : 1);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partialTick) {
        drawerOpen = view.isInventoryOpen();
        width = g.guiWidth();
        height = g.guiHeight();
        card = Math.min(136, width / 4);
        row = (height - 62) / 3;
        toolsX = (width - 5 * SLOT) / 2;
        toolsY = height - SLOT - 3;
        int hit = hit(mx, my);
        List<Component> tip = null;
        for (int i = 0; i < ANCHORS.length; i++) {
            if (drawerOpen && i % 2 == 1) continue;
            var anchor = ANCHORS[i];
            var part = anchor.part();
            int x = cardX(i), y = cardY(i);
            boolean hot = hit == i || hit < 0 && part.name().equalsIgnoreCase(hover);
            var lines = symptoms.get(part);
            boolean abnormal = lines != null && !lines.isEmpty();
            int color = hot || selected == part ? MINT : abnormal ? AMBER : 0xff92b2c4;
            int edge = i % 2 == 0 ? x + card : x;
            DiegesisClient.toScreen(view.toWorld(anchor.x(), 13, anchor.z())).ifPresent(point -> {
                int px = Math.round(point.x), py = Math.round(point.y);
                if (px < 0 || px >= width || py < 0 || py >= height) return;
                int elbow = edge + (px - edge) / 2;
                int line = (color & 0xffffff) | (hot || selected == part ? 0xee000000 : 0x88000000);
                g.hLine(edge, elbow, y + 8, line);
                g.vLine(elbow, y + 8, py, line);
                g.hLine(elbow, px, py, line);
                g.fill(px - 2, py - 2, px + 2, py + 2, color);
            });
            g.fill(x, y, x + card, y + 36, hot || selected == part ? 0xf01a3940 : 0xe011202c);
            g.fill(edge - (i % 2 == 0 ? 2 : 0), y, edge + (i % 2 == 0 ? 0 : 2), y + 36, color);
            text(g, PartNames.name(part), x + 5, y + 3, card - 10, color);
            if (!abnormal) {
                String key = lines == null ? "dghcompat.panel.wait" : installed[3]
                        ? "dghcompat.panel.normal" : "dghcompat.bed.clear";
                text(g, Component.translatable(key), x + 5, y + 18, card - 10, WHITE);
            } else {
                text(g, lines.getFirst(), x + 5, y + 14, card - 10, WHITE);
                if (lines.size() > 1) {
                    var second = lines.size() == 2 ? lines.get(1)
                            : Component.translatable("dghcompat.bed.more", lines.size() - 1);
                    text(g, second, x + 5, y + 25, card - 10, WHITE);
                }
                if (hot) tip = lines;
            }
        }
        if (!blood.isEmpty()) {
            var line = Component.translatable("dghcompat.tools.blood_title", page + 1, blood.size())
                    .append("  ").append(blood.get(page));
            banner(g, line, 3, 0xffffa6a9);
            if (hit == BLOOD_ROW) tip = blood;
        }
        for (int i = 0; i < 5; i++) {
            int x = toolsX + i * SLOT;
            boolean hot = hit == i + 6;
            g.fill(x, toolsY, x + SLOT - 1, toolsY + SLOT, hot ? 0xff34505b : 0xe011202c);
            g.renderItem(icons[i], x + 4, toolsY + 3);
            if (installed[i]) g.renderItemDecorations(mc.font, icons[i], x + 4, toolsY + 3);
            g.fill(x + 2, toolsY + 20, x + SLOT - 3, toolsY + 22, installed[i] ? MINT : 0xff526273);
            if (hot) tip = List.of(Component.translatable(i < 3 ? "dghcompat.tools.full_" + i
                    : "dghcompat.bed.auto_" + i));
        }
        banner(g, ttl > 0 ? message : Component.translatable(installed[3]
                ? "dghcompat.panel.precise" : "dghcompat.bed.visual"), toolsY - 14, MINT);
        if (tip != null) {
            var wrapped = new ArrayList<net.minecraft.util.FormattedCharSequence>();
            for (var line : tip) wrapped.addAll(mc.font.split(line, Math.min(210, width / 2 - 20)));
            g.renderTooltip(mc.font, wrapped, mx, my);
        }
    }

    private void banner(GuiGraphics g, Component text, int y, int color) {
        int w = Math.min(width * 2 / 3, mc.font.width(text) + 12);
        int left = (width - w) / 2;
        g.fill(left, y - 1, left + w, y + 11, 0xec11202c);
        text(g, text, left + 6, y + 1, w - 12, color);
    }

    private void text(GuiGraphics g, Component label, int x, int y, int limit, int color) {
        String value = label.getString();
        if (mc.font.width(value) > limit)
            value = mc.font.plainSubstrByWidth(value, limit - mc.font.width("…")) + "…";
        g.drawString(mc.font, value, x, y, color, false);
    }
}
