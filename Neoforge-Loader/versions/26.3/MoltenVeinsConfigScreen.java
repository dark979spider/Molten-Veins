package com.moltenveins;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;

public class MoltenVeinsConfigScreen extends Screen {

    private final Screen parent;
    private long openTime;
    private int lastBuiltMode = -1;
    private static final int FADE_DURATION = 200;
    private static final int TITLE_DELAY = 600;
    private static final int TITLE_FADE = 400;

    private final List<Toggle> toggles = new ArrayList<>();
    private final List<BlockToggle> blockToggles = new ArrayList<>();
    private final List<GenericSlider> modeSliders = new ArrayList<>();
    private ModeSelector modeSelector;
    private Slider slider;
    private DoneButton doneButton;

    private int px, py, pw, ph;

    private int featLabelY, modeLabelY, limitLabelY, blockLabelY;
    private int moreMiningLabelY, moreModdedLabelY, moreToolLabelY;
    private int page = 0;
    private int scroll = 0, maxScroll = 0;
    private DoneButton pageButton;

    private static final int LABEL_H = 13;
    private static final int SECTION_GAP = 10;

    private static final int COL_ORANGE = 0xFFFF6600;
    private static final int COL_ORANGE_DIM = 0xFFCC5500;
    private static final int COL_GREEN = 0xFF44CC44;
    private static final int COL_RED = 0xFFCC4444;
    private static final int COL_PANEL_BG = 0xCC1A1A2E;
    private static final int COL_PANEL_BORDER = 0xFFFF6600;
    private static final int COL_TEXT = 0xFFDDDDDD;
    private static final int COL_TEXT_DIM = 0xFF999999;

    public MoltenVeinsConfigScreen(Screen parent) {
        super(Component.literal("Molten Veins"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();
        layout();
    }

    private void layout() {
        toggles.clear();
        blockToggles.clear();
        modeSliders.clear();

        MoltenVeinsConfig config = MoltenVeinsConfig.get();
        MiningMode mode = MiningMode.byOrdinal(config.miningMode);
        lastBuiltMode = config.miningMode;

        int cx = this.width / 2;

        pw = Math.min(320, this.width - 40);
        px = cx - pw / 2;

        py = 0;
        int contentBottom = place(config, mode, cx);
        ph = contentBottom + 12;
        int avail = this.height - 20;
        if (ph <= avail) {
            maxScroll = 0;
            scroll = 0;
            py = Math.max(10, (this.height - ph) / 2);
        } else {
            maxScroll = ph - avail;
            scroll = Math.max(0, Math.min(scroll, maxScroll));
            py = 10 - scroll;
        }

        toggles.clear();
        blockToggles.clear();
        modeSliders.clear();
        place(config, mode, cx);
    }

    private int place(MoltenVeinsConfig config, MiningMode mode, int cx) {
        if (page == 1) {
            return placeMore(config, cx);
        }
        int contentLeft = px + 12;
        int contentRight = px + pw - 12;
        int contentWidth = contentRight - contentLeft;
        int halfW = (contentWidth - 8) / 2;

        int y = py + 22;

        featLabelY = y;
        y += LABEL_H;

        toggles.add(new Toggle(contentLeft, y, halfW, "Auto-Smelt",
                () -> config.autoSmeltEnabled, v -> config.autoSmeltEnabled = v));
        toggles.add(new Toggle(contentLeft + halfW + 8, y, halfW, "Vein Mine",
                () -> config.veinMineEnabled, v -> config.veinMineEnabled = v));

        y += 20;
        toggles.add(new Toggle(contentLeft, y, halfW, "XP Bonus",
                () -> config.xpMultiplierEnabled, v -> config.xpMultiplierEnabled = v));
        toggles.add(new Toggle(contentLeft + halfW + 8, y, halfW, "Magnet",
                () -> config.magnetModeEnabled, v -> config.magnetModeEnabled = v));

        y += 16 + SECTION_GAP;
        modeLabelY = y;
        y += LABEL_H;
        modeSelector = new ModeSelector(contentLeft, y, contentWidth, config);

        y += 18 + SECTION_GAP;
        if (mode == MiningMode.TUNNEL) {
            toggles.add(new Toggle(contentLeft, y, contentWidth, "Wide Tunnel (3x3)",
                    () -> config.tunnel3x3, v -> config.tunnel3x3 = v));
            y += 26;
            modeSliders.add(new GenericSlider(contentLeft, y, contentWidth, 2, 32,
                    () -> config.tunnelLength, v -> config.tunnelLength = v,
                    n -> "Length: " + n + " blocks"));
            y += 28;
        } else if (mode == MiningMode.LAYER) {
            modeSliders.add(new GenericSlider(contentLeft, y, contentWidth, 1, 16,
                    () -> config.layerRadius, v -> config.layerRadius = v,
                    r -> "Area: " + (2 * r + 1) + "x" + (2 * r + 1)));
            y += 28;
        }

        limitLabelY = y;
        y += LABEL_H;
        slider = new Slider(contentLeft, y, contentWidth, config);

        y += 14 + 9 + SECTION_GAP;
        blockLabelY = y;
        y += LABEL_H;
        int colW = (contentWidth - 8) / 3;

        blockToggles.add(new BlockToggle(contentLeft, y, colW, "Coal",
                new ItemStack(Items.COAL), () -> config.veinMineCoal, v -> config.veinMineCoal = v));
        blockToggles.add(new BlockToggle(contentLeft + colW + 4, y, colW, "Diamond",
                new ItemStack(Items.DIAMOND), () -> config.veinMineDiamond, v -> config.veinMineDiamond = v));
        blockToggles.add(new BlockToggle(contentLeft + (colW + 4) * 2, y, colW, "Iron",
                new ItemStack(Items.RAW_IRON), () -> config.veinMineIron, v -> config.veinMineIron = v));

        y += 20;
        blockToggles.add(new BlockToggle(contentLeft, y, colW, "Gold",
                new ItemStack(Items.RAW_GOLD), () -> config.veinMineGold, v -> config.veinMineGold = v));
        blockToggles.add(new BlockToggle(contentLeft + colW + 4, y, colW, "Copper",
                new ItemStack(Items.RAW_COPPER), () -> config.veinMineCopper, v -> config.veinMineCopper = v));
        blockToggles.add(new BlockToggle(contentLeft + (colW + 4) * 2, y, colW, "Emerald",
                new ItemStack(Items.EMERALD), () -> config.veinMineEmerald, v -> config.veinMineEmerald = v));

        y += 20;
        blockToggles.add(new BlockToggle(contentLeft, y, colW, "Lapis",
                new ItemStack(Items.LAPIS_LAZULI), () -> config.veinMineLapis, v -> config.veinMineLapis = v));
        blockToggles.add(new BlockToggle(contentLeft + colW + 4, y, colW, "Redstone",
                new ItemStack(Items.REDSTONE), () -> config.veinMineRedstone, v -> config.veinMineRedstone = v));
        blockToggles.add(new BlockToggle(contentLeft + (colW + 4) * 2, y, colW, "Quartz",
                new ItemStack(Items.QUARTZ), () -> config.veinMineQuartz, v -> config.veinMineQuartz = v));

        y += 20;
        blockToggles.add(new BlockToggle(contentLeft, y, colW, "Debris",
                new ItemStack(Blocks.ANCIENT_DEBRIS), () -> config.veinMineAncientDebris, v -> config.veinMineAncientDebris = v));
        blockToggles.add(new BlockToggle(contentLeft + colW + 4, y, colW, "Hay Bale",
                new ItemStack(Blocks.HAY_BLOCK), () -> config.veinMineHayBale, v -> config.veinMineHayBale = v));
        blockToggles.add(new BlockToggle(contentLeft + (colW + 4) * 2, y, colW, "Clay",
                new ItemStack(Blocks.CLAY), () -> config.veinMineClay, v -> config.veinMineClay = v));

        y += 20;
        blockToggles.add(new BlockToggle(contentLeft, y, colW, "Obsidian",
                new ItemStack(Blocks.OBSIDIAN), () -> config.veinMineObsidian, v -> config.veinMineObsidian = v));
        blockToggles.add(new BlockToggle(contentLeft + colW + 4, y, colW, "Crying",
                new ItemStack(Blocks.CRYING_OBSIDIAN), () -> config.veinMineCryingObsidian, v -> config.veinMineCryingObsidian = v));
        blockToggles.add(new BlockToggle(contentLeft + (colW + 4) * 2, y, colW, "Smelt Clay",
                new ItemStack(Items.BRICK), () -> config.autoSmeltClay, v -> config.autoSmeltClay = v));

        y += 28;
        int doneW = 80;
        placeButtons(cx, y);

        return y + 20 - py;
    }
    private void togglePage() {
        page = 1 - page;
        scroll = 0;
        layout();
    }

    private void placeButtons(int cx, int y) {
        int w = 80;
        doneButton = new DoneButton(cx - w - 4, y, w, 20);
        pageButton = new DoneButton(cx + 4, y, w, 20);
        pageButton.label = page == 0 ? "MORE  >" : "<  BACK";
    }

    private int placeMore(MoltenVeinsConfig config, int cx) {
        modeSelector = null;
        slider = null;
        int contentLeft = px + 12;
        int contentWidth = pw - 24;
        int halfW = (contentWidth - 8) / 2;
        int y = py + 22;

        moreMiningLabelY = y;
        y += LABEL_H;
        toggles.add(new Toggle(contentLeft, y, contentWidth, "Mine Deepslate Ores Together",
                () -> config.mixedOreVeins, v -> config.mixedOreVeins = v));
        y += 20;
        toggles.add(new Toggle(contentLeft, y, contentWidth, "Spare Torches, Rails & Plants",
                () -> config.protectPlacedBlocks, v -> config.protectPlacedBlocks = v));
        y += 20;
        toggles.add(new Toggle(contentLeft, y, contentWidth, "Scroll Mode Switching (bind a key)",
                () -> config.scrollCycleEnabled, v -> config.scrollCycleEnabled = v));

        y += 16 + SECTION_GAP;
        moreModdedLabelY = y;
        y += LABEL_H;
        toggles.add(new Toggle(contentLeft, y, halfW, "Vein Mine",
                () -> config.veinMineModdedOres, v -> config.veinMineModdedOres = v));
        toggles.add(new Toggle(contentLeft + halfW + 8, y, halfW, "Auto-Smelt",
                () -> config.autoSmeltModdedOres, v -> config.autoSmeltModdedOres = v));

        y += 16 + SECTION_GAP;
        moreToolLabelY = y;
        y += LABEL_H;
        toggles.add(new Toggle(contentLeft, y, contentWidth, "Stop Before My Tool Breaks",
                () -> config.protectToolEnabled, v -> config.protectToolEnabled = v));
        y += 26;
        modeSliders.add(new GenericSlider(contentLeft, y, contentWidth, 1, 100,
                () -> Math.min(config.toolDurabilityReserve, 100), v -> config.toolDurabilityReserve = v,
                n -> "Stop with " + (config.toolDurabilityReserve > 100 ? config.toolDurabilityReserve : n)
                        + " durability left"));
        y += 28;
        placeButtons(cx, y);
        return y + 20 - py;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float delta) {
        if (MoltenVeinsConfig.get().miningMode != lastBuiltMode) {
            layout();
        }

        float alpha = getAlpha();
        if (alpha <= 0) return;

        int overlayAlpha = (int)(alpha * 0.6f * 255);
        gfx.fill(0, 0, this.width, this.height, (overlayAlpha << 24));

        int panelAlpha = (int)(alpha * ((COL_PANEL_BG >> 24) & 0xFF));
        int panelColor = (panelAlpha << 24) | (COL_PANEL_BG & 0x00FFFFFF);
        gfx.fill(px, py, px + pw, py + ph, panelColor);

        int borderAlpha = (int)(alpha * 255);
        int borderColor = (borderAlpha << 24) | (COL_PANEL_BORDER & 0x00FFFFFF);
        gfx.fill(px, py, px + pw, py + 1, borderColor);
        gfx.fill(px, py + ph - 1, px + pw, py + ph, borderColor);
        gfx.fill(px, py, px + 1, py + ph, borderColor);
        gfx.fill(px + pw - 1, py, px + pw, py + ph, borderColor);

        long elapsed = System.currentTimeMillis() - openTime;
        float titleAlpha = 0;
        if (elapsed > TITLE_DELAY) {
            titleAlpha = Math.min(1.0f, (elapsed - TITLE_DELAY) / (float) TITLE_FADE);
        }
        if (titleAlpha > 0) {
            int ta = (int)(titleAlpha * alpha * 255);
            int titleColor = (ta << 24) | (COL_ORANGE & 0x00FFFFFF);
            String title = "MOLTEN VEINS";
            int titleW = this.font.width(title);
            gfx.text(this.font, title, px + pw / 2 - titleW / 2, py + 8, titleColor, false);
        }

        if (page == 0) { drawSectionLabel(gfx, "Features", featLabelY, alpha); } else { drawSectionLabel(gfx, "Mining", moreMiningLabelY, alpha); drawSectionLabel(gfx, "Modded Ores", moreModdedLabelY, alpha); drawSectionLabel(gfx, "Tool Protection", moreToolLabelY, alpha); }

        for (Toggle t : toggles) { t.render(gfx, mouseX, mouseY, alpha); }

        if (page == 0) drawSectionLabel(gfx, "Mode", modeLabelY, alpha);
        if (modeSelector != null) modeSelector.render(gfx, mouseX, mouseY, alpha);

        for (GenericSlider ms : modeSliders) { ms.render(gfx, mouseX, mouseY, alpha); }

        if (page == 0) drawSectionLabel(gfx, "Mining Limit", limitLabelY, alpha);
        if (slider != null) slider.render(gfx, mouseX, mouseY, alpha);

        if (page == 0) drawSectionLabel(gfx, "Block Toggles  (modded ores work too)", blockLabelY, alpha);

        for (BlockToggle bt : blockToggles) { bt.render(gfx, mouseX, mouseY, alpha); }

        if (doneButton != null) { doneButton.render(gfx, mouseX, mouseY, alpha); if (pageButton != null) pageButton.render(gfx, mouseX, mouseY, alpha); drawScrollHint(gfx, alpha); }

    }

    private void drawSectionLabel(GuiGraphicsExtractor gfx, String text, int y, float alpha) {
        int a = (int)(alpha * 180);
        int color = (a << 24) | (COL_TEXT_DIM & 0x00FFFFFF);
        gfx.text(this.font, text, px + 12, y, color, false);
    }

    private float getAlpha() {
        long elapsed = System.currentTimeMillis() - openTime;
        return Math.min(1.0f, elapsed / (float) FADE_DURATION);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float delta) { }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }
        int mx = (int) event.x();
        int my = (int) event.y();
        if (underScrollHint(my)) { return true; }

        for (Toggle t : toggles) { if (t.isHovered(mx, my)) { t.toggle(); return true; } }
        for (BlockToggle bt : blockToggles) { if (bt.isHovered(mx, my)) { bt.toggle(); return true; } }
        if (modeSelector != null && modeSelector.handleClick(mx, my)) { return true; }
        for (GenericSlider ms : modeSliders) { if (ms.isHovered(mx, my)) { ms.click(mx); return true; } }
        if (slider != null && slider.isHovered(mx, my)) { slider.click(mx); return true; }
        if (pageButton != null && pageButton.isHovered(mx, my)) { togglePage(); return true; }
        if (doneButton != null && doneButton.isHovered(mx, my)) { startClose(); return true; }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            boolean handled = false;
            for (GenericSlider ms : modeSliders) {
                if (ms.dragging) { ms.drag((int) event.x()); handled = true; }
            }
            if (slider != null && slider.dragging) { slider.drag((int) event.x()); handled = true; }
            if (handled) { return true; }
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            if (slider != null) slider.dragging = false;
            for (GenericSlider ms : modeSliders) ms.dragging = false;
        }
        return super.mouseReleased(event);
    }

    private void startClose() { this.minecraft.gui.setScreen(parent); }

    @Override
    public void onClose() { this.minecraft.gui.setScreen(parent); }

    @Override
    public void removed() { MoltenVeinsConfig.save(); super.removed(); }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll > 0 && scrollY != 0) {
            scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.round(scrollY * 20)));
            layout();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private boolean underScrollHint(int my) {
        return maxScroll > 0 && scroll < maxScroll && my >= this.height - 14;
    }

    private void drawScrollHint(GuiGraphicsExtractor gfx, float alpha) {
        if (maxScroll <= 0 || scroll >= maxScroll) return;
        int a = (int)(alpha * 230);
        gfx.fill(px, this.height - 14, px + pw, this.height, (a << 24) | 0x001A1A2E);
        drawSectionLabel(gfx, "Scroll down for more", this.height - 11, alpha);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private class ModeSelector {
        final int x, y, w; final MoltenVeinsConfig config;
        private static final int H = 18, ARROW_W = 18;
        ModeSelector(int x, int y, int w, MoltenVeinsConfig config) {
            this.x = x; this.y = y; this.w = w; this.config = config;
        }
        void render(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float alpha) {
            int a = (int)(alpha * 255); if (a <= 0) return;
            gfx.fill(x, y, x + w, y + H, ((int)(alpha * 80) << 24) | 0x00222233);
            boolean leftHover = inLeftArrow(mouseX, mouseY);
            boolean rightHover = inRightArrow(mouseX, mouseY);
            int leftCol = (a << 24) | ((leftHover ? COL_ORANGE : COL_TEXT_DIM) & 0x00FFFFFF);
            gfx.text(font, "<", x + 6, y + 5, leftCol, false);
            int rightCol = (a << 24) | ((rightHover ? COL_ORANGE : COL_TEXT_DIM) & 0x00FFFFFF);
            gfx.text(font, ">", x + w - 12, y + 5, rightCol, false);
            MiningMode mode = MiningMode.byOrdinal(config.miningMode);
            String name = mode.displayName; int nameW = font.width(name);
            int textColor = (a << 24) | (COL_ORANGE & 0x00FFFFFF);
            gfx.text(font, name, x + w / 2 - nameW / 2, y + 5, textColor, false);
        }
        boolean inLeftArrow(int mx, int my) { return mx >= x && mx <= x + ARROW_W && my >= y && my <= y + H; }
        boolean inRightArrow(int mx, int my) { return mx >= x + w - ARROW_W && mx <= x + w && my >= y && my <= y + H; }
        boolean handleClick(int mx, int my) {
            if (inLeftArrow(mx, my)) { cycle(-1); return true; }
            if (inRightArrow(mx, my)) { cycle(1); return true; }
            if (mx >= x && mx <= x + w && my >= y && my <= y + H) { cycle(1); return true; }
            return false;
        }
        void cycle(int dir) {
            MiningMode current = MiningMode.byOrdinal(config.miningMode);
            MiningMode next = dir >= 0 ? current.next() : current.prev();
            config.miningMode = next.ordinal();
        }
    }

    private class GenericSlider {
        final int x, y, w, min, max;
        final Supplier<Integer> getter; final Consumer<Integer> setter;
        final IntFunction<String> labelFn;
        boolean dragging = false;
        private static final int H = 14;
        GenericSlider(int x, int y, int w, int min, int max,
                      Supplier<Integer> getter, Consumer<Integer> setter, IntFunction<String> labelFn) {
            this.x = x; this.y = y; this.w = w; this.min = min; this.max = max;
            this.getter = getter; this.setter = setter; this.labelFn = labelFn;
        }
        void render(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float alpha) {
            int a = (int)(alpha * 255); if (a <= 0) return;
            int trackY = y + 4; int trackH = 6;
            gfx.fill(x, trackY, x + w, trackY + trackH, ((int)(alpha * 210) << 24) | 0x00514F5E);
            float pct = getPercent(); int fillW = (int)(w * pct);
            gfx.fill(x, trackY, x + fillW, trackY + trackH, (a << 24) | (COL_ORANGE & 0x00FFFFFF));
            int knobX = x + fillW - 3;
            gfx.fill(knobX, trackY - 1, knobX + 6, trackY + trackH + 1, (a << 24) | 0x00FFFFFF);
            String val = labelFn.apply(getter.get()); int valW = font.width(val);
            gfx.text(font, val, x + w / 2 - valW / 2, y + H, (a << 24) | (COL_TEXT & 0x00FFFFFF), false);
        }
        float getPercent() { return (float)(getter.get() - min) / (max - min); }
        void click(int mx) { dragging = true; updateValue(mx); }
        void drag(int mx) { updateValue(mx); }
        void updateValue(int mx) {
            float pct = Math.max(0, Math.min(1, (float)(mx - x) / w));
            int val = min + Math.round(pct * (max - min));
            setter.accept(val);
        }
        boolean isHovered(int mx, int my) { return mx >= x && mx <= x + w && my >= y && my <= y + H + 6; }
    }

    private class Toggle {
        final int x, y, w; final String label;
        final Supplier<Boolean> getter; final Consumer<Boolean> setter;
        private static final int H = 16, PILL_W = 24, PILL_H = 12;
        Toggle(int x, int y, int w, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
            this.x = x; this.y = y; this.w = w; this.label = label; this.getter = getter; this.setter = setter;
        }
        void render(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float alpha) {
            int a = (int)(alpha * 255); if (a <= 0) return;
            boolean on = getter.get(); boolean hovered = isHovered(mouseX, mouseY);
            gfx.text(font, label, x, y + 3, (a << 24) | (COL_TEXT & 0x00FFFFFF), false);
            int pillX = x + w - PILL_W; int pillY = y + (H - PILL_H) / 2;
            int bgColor = on ? COL_GREEN : COL_RED;
            if (hovered) bgColor = brighten(bgColor, 30);
            gfx.fill(pillX, pillY, pillX + PILL_W, pillY + PILL_H, (a << 24) | (bgColor & 0x00FFFFFF));
            int knobSize = PILL_H - 2;
            int knobX = on ? pillX + PILL_W - knobSize - 1 : pillX + 1;
            gfx.fill(knobX, pillY + 1, knobX + knobSize, pillY + 1 + knobSize, (a << 24) | 0x00FFFFFF);
        }
        boolean isHovered(int mx, int my) { return mx >= x && mx <= x + w && my >= y && my <= y + H; }
        void toggle() { setter.accept(!getter.get()); }
    }

    private class BlockToggle {
        final int x, y, w; final String label; final ItemStack icon;
        final Supplier<Boolean> getter; final Consumer<Boolean> setter;
        private static final int H = 16, CHECK_SIZE = 10, ICON_W = 16;
        BlockToggle(int x, int y, int w, String label, ItemStack icon, Supplier<Boolean> getter, Consumer<Boolean> setter) {
            this.x = x; this.y = y; this.w = w; this.label = label; this.icon = icon; this.getter = getter; this.setter = setter;
        }
        void render(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float alpha) {
            int a = (int)(alpha * 255); if (a <= 0) return;
            boolean on = getter.get(); boolean hovered = isHovered(mouseX, mouseY);
            if (hovered) gfx.fill(x, y, x + w, y + H, (int)(alpha * 40) << 24 | 0x00FFFFFF);
            gfx.item(icon, x, y);
            gfx.text(font, label, x + ICON_W + 4, y + 4, (a << 24) | (COL_TEXT & 0x00FFFFFF), false);
            int cbX = x + w - CHECK_SIZE - 2; int cbY = y + (H - CHECK_SIZE) / 2;
            gfx.fill(cbX, cbY, cbX + CHECK_SIZE, cbY + CHECK_SIZE, (a << 24) | (COL_TEXT_DIM & 0x00FFFFFF));
            gfx.fill(cbX + 1, cbY + 1, cbX + CHECK_SIZE - 1, cbY + CHECK_SIZE - 1, (a << 24) | 0x00111111);
            if (on) gfx.fill(cbX + 2, cbY + 2, cbX + CHECK_SIZE - 2, cbY + CHECK_SIZE - 2, (a << 24) | (COL_GREEN & 0x00FFFFFF));
        }
        boolean isHovered(int mx, int my) { return mx >= x && mx <= x + w && my >= y && my <= y + H; }
        void toggle() { setter.accept(!getter.get()); }
    }

    private class Slider {
        final int x, y, w; final MoltenVeinsConfig config; boolean dragging = false;
        private static final int H = 14; private static final int MIN = 1; private static final int MAX = 256;
        Slider(int x, int y, int w, MoltenVeinsConfig config) { this.x = x; this.y = y; this.w = w; this.config = config; }
        void render(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float alpha) {
            int a = (int)(alpha * 255); if (a <= 0) return;
            int trackY = y + 4; int trackH = 6;
            gfx.fill(x, trackY, x + w, trackY + trackH, ((int)(alpha * 210) << 24) | 0x00514F5E);
            float pct = getPercent(); int fillW = (int)(w * pct);
            gfx.fill(x, trackY, x + fillW, trackY + trackH, (a << 24) | (COL_ORANGE & 0x00FFFFFF));
            int knobX = x + fillW - 3;
            gfx.fill(knobX, trackY - 1, knobX + 6, trackY + trackH + 1, (a << 24) | 0x00FFFFFF);
            String val = config.maxVeinSize + " blocks"; int valW = font.width(val);
            gfx.text(font, val, x + w / 2 - valW / 2, y + H, (a << 24) | (COL_TEXT & 0x00FFFFFF), false);
        }
        float getPercent() { return (float)(config.maxVeinSize - MIN) / (MAX - MIN); }
        void click(int mx) { dragging = true; updateValue(mx); }
        void drag(int mx) { updateValue(mx); }
        void updateValue(int mx) { float pct = Math.max(0, Math.min(1, (float)(mx - x) / w)); config.maxVeinSize = MIN + Math.round(pct * (MAX - MIN)); }
        boolean isHovered(int mx, int my) { return mx >= x && mx <= x + w && my >= y && my <= y + H + 10; }
    }

    private class DoneButton {
        final int x, y, w, h;
        String label = "DONE";
        DoneButton(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
        void render(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float alpha) {
            int a = (int)(alpha * 255); if (a <= 0) return;
            boolean hovered = isHovered(mouseX, mouseY);
            int bg = (a << 24) | ((hovered ? COL_ORANGE : COL_ORANGE_DIM) & 0x00FFFFFF);
            gfx.fill(x, y, x + w, y + h, bg);
            int borderA = (int)(alpha * 200); int border = (borderA << 24) | (COL_ORANGE & 0x00FFFFFF);
            gfx.fill(x, y, x + w, y + 1, border); gfx.fill(x, y + h - 1, x + w, y + h, border);
            gfx.fill(x, y, x + 1, y + h, border); gfx.fill(x + w - 1, y, x + w, y + h, border);
            String text = label; int textW = font.width(text);
            gfx.text(font, text, x + w / 2 - textW / 2, y + (h - 8) / 2, (a << 24) | 0x00FFFFFF, false);
        }
        boolean isHovered(int mx, int my) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }
    }

    private static int brighten(int color, int amount) {
        int r = Math.min(255, ((color >> 16) & 0xFF) + amount);
        int g = Math.min(255, ((color >> 8) & 0xFF) + amount);
        int b = Math.min(255, (color & 0xFF) + amount);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
