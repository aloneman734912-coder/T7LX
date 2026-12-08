package com.t7lx;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class T7LXScreen extends Screen {
    private static final int BLUE = 0xFF39A9FF;
    private static final int PANEL = 0xF20B1424;
    private static final int PANEL_HEIGHT = 470;
    private boolean showCpsSlider;

    public T7LXScreen() {
        super(Component.literal("T7LX"));
    }

    @Override
    protected void init() {
        int panelWidth = 340;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;

        this.addRenderableWidget(Button.builder(freecamLabel(), button -> {
            T7LXClient.toggleFreecam();
            button.setMessage(freecamLabel());
        }).bounds(x + 18, y + 70, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(crystalMacroLabel(), button -> {
            T7LXClient.toggleCrystalMacro();
            button.setMessage(crystalMacroLabel());
        }).bounds(x + 18, y + 103, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(autoTotemLabel(), button -> {
            T7LXClient.toggleAutoTotem();
            button.setMessage(autoTotemLabel());
        }).bounds(x + 18, y + 136, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(speedMineLabel(), button -> {
            T7LXClient.toggleSpeedMine();
            button.setMessage(speedMineLabel());
        }).bounds(x + 18, y + 169, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(anchorMacroLabel(), button -> {\n            AnchorMacro.toggle();\n            button.setMessage(anchorMacroLabel());\n        }).bounds(x + 18, y + 202, panelWidth - 36, 27).build());\n\n        this.addRenderableWidget(Button.builder(Component.literal("Anchor slot: " + AnchorMacro.getAnchorSlot() + "  [-]"), button -> {\n            AnchorMacro.setAnchorSlot(AnchorMacro.getAnchorSlot() == 1 ? 9 : AnchorMacro.getAnchorSlot() - 1);\n            button.setMessage(Component.literal("Anchor slot: " + AnchorMacro.getAnchorSlot() + "  [-]"));\n        }).bounds(x + 18, y + 235, 145, 24).build());\n        this.addRenderableWidget(Button.builder(Component.literal("Anchor slot [+]"), button -> {\n            AnchorMacro.setAnchorSlot(AnchorMacro.getAnchorSlot() == 9 ? 1 : AnchorMacro.getAnchorSlot() + 1);\n            button.setMessage(Component.literal("Anchor slot: " + AnchorMacro.getAnchorSlot() + "  [+]"));\n        }).bounds(x + 177, y + 235, 145, 24).build());\n        this.addRenderableWidget(Button.builder(Component.literal("Glowstone slot: " + AnchorMacro.getGlowstoneSlot() + "  [-]"), button -> {\n            AnchorMacro.setGlowstoneSlot(AnchorMacro.getGlowstoneSlot() == 1 ? 9 : AnchorMacro.getGlowstoneSlot() - 1);\n            button.setMessage(Component.literal("Glowstone slot: " + AnchorMacro.getGlowstoneSlot() + "  [-]"));\n        }).bounds(x + 18, y + 264, 145, 24).build());\n        this.addRenderableWidget(Button.builder(Component.literal("Glowstone slot [+]"), button -> {\n            AnchorMacro.setGlowstoneSlot(AnchorMacro.getGlowstoneSlot() == 9 ? 1 : AnchorMacro.getGlowstoneSlot() + 1);\n            button.setMessage(Component.literal("Glowstone slot: " + AnchorMacro.getGlowstoneSlot() + "  [+]"));\n        }).bounds(x + 177, y + 264, 145, 24).build());\n\n        this.addRenderableWidget(Button.builder(builderModeLabel(), button -> {
            LitematicaBuilder.toggleMode();
            button.setMessage(builderModeLabel());
        }).bounds(x + 18, y + 302, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(builderRunLabel(), button -> {
            LitematicaBuilder.pauseOrResume();
            button.setMessage(builderRunLabel());
        }).bounds(x + 18, y + 335, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(Component.literal("Litematica Builder: STOP"), button -> {
            LitematicaBuilder.stop();
            this.clearWidgets();
            this.init();
        }).bounds(x + 18, y + 368, panelWidth - 36, 27).build());

        if (showCpsSlider) {
            this.addRenderableWidget(new AbstractSliderButton(
                    x + 18, y + 420, panelWidth - 36, 20,
                    Component.literal("Crystal CPS: " + T7LXClient.getCrystalCps()),
                    (T7LXClient.getCrystalCps() - 1) / 39.0) {
                @Override
                protected void updateMessage() {
                    int cps = 1 + (int) Math.round(this.value * 39.0);
                    this.setMessage(Component.literal("Crystal CPS: " + cps));
                }

                @Override
                protected void applyValue() {
                    T7LXClient.setCrystalCps(1 + (int) Math.round(this.value * 39.0));
                }
            });
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int x = (this.width - 340) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;
        boolean onCrystalOption = mouseX >= x + 18 && mouseX <= x + 322
                && mouseY >= y + 103 && mouseY <= y + 130;
        if (button == 1 && onCrystalOption) {
            showCpsSlider = !showCpsSlider;
            this.clearWidgets();
            this.init();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static Component anchorMacroLabel() {\n        return Component.literal("Anchor Macro: " + (AnchorMacro.isEnabled() ? "ON" : "OFF") + " (hold right-click)");\n    }\n\n    private static Component speedMineLabel() {
        return Component.literal("T7LXs Speed mine: " + (T7LXClient.isSpeedMineEnabled() ? "ON" : "OFF") + " (8x)");
    }

    private static Component freecamLabel() {
        return Component.literal("Freecam: " + (T7LXClient.isFreecamEnabled() ? "ON" : "OFF"));
    }

    private static Component autoTotemLabel() {
        return Component.literal("Auto Totem: " + (T7LXClient.isAutoTotemEnabled() ? "ON" : "OFF"));
    }

    private static Component crystalMacroLabel() {
        return Component.literal("Crystal Macro: " + (T7LXClient.isCrystalMacroEnabled() ? "ON" : "OFF")
                + "  (Right-click for CPS)");
    }

    private static Component builderModeLabel() {
        return Component.literal("Litematica Mode: " + LitematicaBuilder.getMode());
    }

    private static Component builderRunLabel() {
        String label = LitematicaBuilder.isRunning()
                ? (LitematicaBuilder.isPaused() ? "RESUME" : "PAUSE")
                : "START";
        return Component.literal("Litematica Builder: " + label);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = 340;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(x, y, x + panelWidth, y + PANEL_HEIGHT, PANEL);
        graphics.fill(x, y, x + panelWidth, y + 3, BLUE);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(this.font, "T7LX", this.width / 2 - this.font.width("T7LX") / 2,
                y + 14, 0xFFFFFFFF, true);
        graphics.text(this.font, "CLIENT MOD MENU", this.width / 2 - this.font.width("CLIENT MOD MENU") / 2,
                y + 33, 0xFF8AA9C8, true);
        graphics.text(this.font, "Litematica: " + LitematicaBuilder.getStatus(),
                x + 18, y + 312, 0xFFB7D5F2, true);
        graphics.text(this.font, "Blocks placed: " + LitematicaBuilder.getPlacedCount(),
                x + 18, y + 416, 0xFF8AA9C8, true);
        if (showCpsSlider) {
            graphics.text(this.font, "Adjust crystal placements per second (1-40)",
                    x + 18, y + 444, 0xFF8AA9C8, true);
        }
        graphics.text(this.font, "RIGHT SHIFT  -  CLOSE MENU",
                this.width / 2 - this.font.width("RIGHT SHIFT  -  CLOSE MENU") / 2,
                y + 453, 0xFF8AA9C8, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
