package com.springfestival.client;

import com.springfestival.couplet.CoupletData;
import com.springfestival.couplet.CoupletInk;
import com.springfestival.couplet.CoupletPresets;
import com.springfestival.couplet.CoupletStyle;
import com.springfestival.couplet.CoupletTableMenu;
import com.springfestival.couplet.CoupletType;
import com.springfestival.network.CraftCoupletPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class CoupletTableScreen extends AbstractContainerScreen<CoupletTableMenu> {
    private CoupletType activeType = CoupletType.UPPER;
    private CoupletStyle style = CoupletStyle.RED_GOLD;
    private CoupletInk ink = CoupletInk.GOLD;
    private boolean inverted = false;
    private boolean wideOrTall = true;
    private int presetIndex = 0;
    private int fuCharIndex = 0;

    private String upperText = CoupletPresets.ALL.get(0).upper();
    private String lowerText = CoupletPresets.ALL.get(0).lower();
    private String horizontalText = CoupletPresets.ALL.get(0).horizontal();
    private String fuText = "福";

    private EditBox textBox;
    private Button styleBtn;
    private Button inkBtn;
    private Button contextBtn;
    private Button singleCraftBtn;
    private Button fullSetBtn;
    private Button[] tabButtons = new Button[4];

    public CoupletTableScreen(CoupletTableMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 262;
        this.imageHeight = 220;
        this.inventoryLabelX = 88;
        this.inventoryLabelY = 120;
    }

    @Override
    protected void init() {
        super.init();
        int x0 = this.leftPos;
        int y0 = this.topPos;

        // 4 mode tabs
        CoupletType[] types = CoupletType.values();
        for (int i = 0; i < types.length; i++) {
            final CoupletType t = types[i];
            tabButtons[i] = this.addRenderableWidget(Button.builder(
                    Component.literal(t.getDisplayName()),
                    btn -> switchTab(t)
            ).bounds(x0 + 10 + i * 38, y0 + 20, 36, 16).build());
        }

        // Main Chinese text EditBox
        this.textBox = new EditBox(this.font, x0 + 10, y0 + 42, 150, 18, Component.literal("输入文字"));
        this.textBox.setMaxLength(16);
        this.textBox.setValue(getCurrentText());
        this.textBox.setResponder(this::setCurrentText);
        this.addRenderableWidget(this.textBox);

        // Style & ink buttons
        this.styleBtn = this.addRenderableWidget(Button.builder(
                Component.literal("纸：" + style.getDisplayName()),
                btn -> {
                    style = style.next();
                    styleBtn.setMessage(Component.literal("纸：" + style.getDisplayName()));
                }
        ).bounds(x0 + 10, y0 + 64, 74, 16).build());

        this.inkBtn = this.addRenderableWidget(Button.builder(
                Component.literal("墨：" + ink.getDisplayName()),
                btn -> {
                    ink = ink.next();
                    inkBtn.setMessage(Component.literal("墨：" + ink.getDisplayName()));
                }
        ).bounds(x0 + 86, y0 + 64, 74, 16).build());

        // Context button (正/倒福 or 双格/单格) + Random Classic Couplet Preset
        this.contextBtn = this.addRenderableWidget(Button.builder(
                Component.literal(""),
                btn -> {
                    if (activeType == CoupletType.FU) {
                        inverted = !inverted;
                    } else {
                        wideOrTall = !wideOrTall;
                    }
                    refreshButtons();
                }
        ).bounds(x0 + 10, y0 + 82, 74, 16).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("换经典吉言"),
                btn -> {
                    if (activeType == CoupletType.FU) {
                        fuCharIndex = (fuCharIndex + 1) % CoupletPresets.FU_CHARS.size();
                        fuText = CoupletPresets.FU_CHARS.get(fuCharIndex);
                        textBox.setValue(fuText);
                    } else {
                        presetIndex = (presetIndex + 1) % CoupletPresets.ALL.size();
                        CoupletPresets.Preset p = CoupletPresets.get(presetIndex);
                        upperText = p.upper();
                        lowerText = p.lower();
                        horizontalText = p.horizontal();
                        textBox.setValue(getCurrentText());
                    }
                }
        ).bounds(x0 + 86, y0 + 82, 74, 16).build());

        // Craft buttons
        this.singleCraftBtn = this.addRenderableWidget(Button.builder(
                Component.literal("题写单件"),
                btn -> sendCraft(false)
        ).bounds(x0 + 10, y0 + 100, 74, 16).build());

        this.fullSetBtn = this.addRenderableWidget(Button.builder(
                Component.literal("一键整副"),
                btn -> sendCraft(true)
        ).bounds(x0 + 86, y0 + 100, 74, 16).build());

        refreshButtons();
        this.setInitialFocus(this.textBox);
    }

    private void switchTab(CoupletType type) {
        this.activeType = type;
        this.textBox.setValue(getCurrentText());
        this.textBox.setMaxLength(type.getMaxLength());
        refreshButtons();
    }

    private void refreshButtons() {
        for (int i = 0; i < CoupletType.values().length; i++) {
            tabButtons[i].active = (CoupletType.values()[i] != activeType);
        }
        if (activeType == CoupletType.FU) {
            contextBtn.setMessage(Component.literal(inverted ? "方向：倒福" : "方向：正福"));
        } else if (activeType.isVertical()) {
            contextBtn.setMessage(Component.literal(wideOrTall ? "大门双格联" : "单格小联"));
        } else {
            contextBtn.setMessage(Component.literal(wideOrTall ? "双门宽横批" : "标准横批"));
        }
    }

    private String getCurrentText() {
        return switch (activeType) {
            case UPPER -> upperText;
            case LOWER -> lowerText;
            case HORIZONTAL -> horizontalText;
            case FU -> fuText;
        };
    }

    private void setCurrentText(String value) {
        switch (activeType) {
            case UPPER -> upperText = value;
            case LOWER -> lowerText = value;
            case HORIZONTAL -> horizontalText = value;
            case FU -> fuText = value;
        }
    }

    private void sendCraft(boolean fullSet) {
        PacketDistributor.sendToServer(new CraftCoupletPayload(
                fullSet, activeType,
                upperText, lowerText, horizontalText, fuText,
                style, ink, inverted, wideOrTall
        ));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.textBox.isFocused()) {
            if (keyCode == 256) { // Escape closes screen
                this.minecraft.player.closeContainer();
                return true;
            }
            // Don't let E/inventory key close screen while typing!
            return this.textBox.keyPressed(keyCode, scanCode, modifiers) || this.textBox.canConsumeInput();
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x0 = this.leftPos;
        int y0 = this.topPos;
        int w = this.imageWidth;
        int h = this.imageHeight;

        // Ornate Chinese rosewood-red & gold lacquer panel
        g.fill(x0, y0, x0 + w, y0 + h, 0xFF3E1212);
        g.fill(x0 + 2, y0 + 2, x0 + w - 2, y0 + h - 2, 0xFFD49D28);
        g.fill(x0 + 4, y0 + 4, x0 + w - 4, y0 + h - 4, 0xFF5A1717);
        g.fill(x0 + 6, y0 + 6, x0 + w - 6, y0 + h - 6, 0xFFF5E6C8);

        // Header banner
        g.fill(x0 + 6, y0 + 6, x0 + w - 6, y0 + 18, 0xFF9E171B);
        g.fill(x0 + 6, y0 + 18, x0 + w - 6, y0 + 19, 0xFFE6B438);

        // Material slot box on bottom-left
        g.fill(x0 + 10, y0 + 125, x0 + 72, y0 + 196, 0xFF8C1C1F);
        g.fill(x0 + 12, y0 + 127, x0 + 70, y0 + 194, 0xFFEAD2A8);
        drawSlotFrame(g, x0 + 17, y0 + 130);
        drawSlotFrame(g, x0 + 43, y0 + 130);

        // Live preview frame on right
        int px = x0 + 168;
        int py = y0 + 21;
        int pw = 84;
        int ph = 94;
        g.fill(px, py, px + pw, py + ph, 0xFF7D1B1E);
        g.fill(px + 2, py + 2, px + pw - 2, py + ph - 2, 0xFF3A1F18);
        drawPreview(g, px + 4, py + 4, pw - 8, ph - 8);

        // Player inventory slots
        int invX = x0 + 87;
        int invY = y0 + 130;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                drawSlotFrame(g, invX + c * 18, invY + r * 18);
            }
        }
        for (int c = 0; c < 9; c++) {
            drawSlotFrame(g, invX + c * 18, invY + 58);
        }
    }

    private void drawSlotFrame(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF8F6B3A);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFFD9C39C);
    }

    private void drawPreview(GuiGraphics g, int x, int y, int w, int h) {
        int paper = style.getPaperColor();
        int border = style.getBorderColor();
        int inkCol = ink.getColor();

        if (activeType == CoupletType.FU) {
            int sz = 44;
            int fx = x + (w - sz) / 2;
            int fy = y + (h - sz) / 2;
            g.fill(fx, fy, fx + sz, fy + sz, border);
            g.fill(fx + 3, fy + 3, fx + sz - 3, fy + sz - 3, paper);
            String ch = CoupletData.sanitizeText(fuText, CoupletType.FU);
            g.pose().pushPose();
            g.pose().translate(x + w / 2.0F, y + h / 2.0F, 0);
            if (inverted) {
                g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
            }
            g.pose().scale(2.8F, 2.8F, 1.0F);
            g.drawCenteredString(this.font, ch, 0, -4, inkCol);
            g.pose().popPose();
            return;
        }

        // Miniature couplet gate preview: 横批 on top, 上联 left, 下联 right
        int bx = x + 10;
        int by = y + 4;
        int bw = w - 20;
        int bh = 16;
        g.fill(bx, by, bx + bw, by + bh, border);
        g.fill(bx + 2, by + 2, bx + bw - 2, by + bh - 2, paper);
        String hor = CoupletData.sanitizeText(horizontalText, CoupletType.HORIZONTAL);
        g.drawCenteredString(this.font, hor, x + w / 2, by + 4, inkCol);

        drawMiniVertical(g, x + 8, y + 24, 18, h - 28, CoupletData.sanitizeText(upperText, CoupletType.UPPER));
        drawMiniVertical(g, x + w - 26, y + 24, 18, h - 28, CoupletData.sanitizeText(lowerText, CoupletType.LOWER));
    }

    private void drawMiniVertical(GuiGraphics g, int x, int y, int w, int h, String text) {
        g.fill(x, y, x + w, y + h, style.getBorderColor());
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, style.getPaperColor());
        CoupletData tmp = new CoupletData(text, CoupletType.UPPER, style, ink, false, true);
        String[] chars = tmp.splitCodePoints();
        int n = Math.max(1, chars.length);
        float innerH = h - 6.0F;
        float step = innerH / n;
        float sc = Math.min(1.0F, step / 9.0F);
        for (int i = 0; i < n; i++) {
            float cy = y + 3 + (i + 0.5F) * step;
            g.pose().pushPose();
            g.pose().translate(x + w / 2.0F, cy, 0);
            g.pose().scale(sc, sc, 1.0F);
            g.drawCenteredString(this.font, chars[i], 0, -4, ink.getColor());
            g.pose().popPose();
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawCenteredString(this.font, "§6新春春联与福字书写台", this.imageWidth / 2, 8, 0xFFFFE57F);
        g.drawString(this.font, "红纸", 17, 148, 0xFF7A1414, false);
        g.drawString(this.font, "金墨", 43, 148, 0xFF7A1414, false);
        boolean free = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        g.drawString(this.font, free ? "创造免费" : "单:1纸1墨", 15, 162, 0xFF5A2E14, false);
        if (!free) {
            g.drawString(this.font, "套:3纸1墨", 15, 174, 0xFF5A2E14, false);
        }
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF4A2510, false);
    }
}
