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
    private static final int PANEL_HEIGHT = 410;
    private boolean showCrystalCpsSlider;

    public T7LXScreen() {
        super(Component.literal("T7LX"));
    }

    @Override
    protected void init() {
        int panelWidth = 340;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;

        this.addRenderableWidget(Button.builder(Component.literal("T7LX??"), button ->
                this.minecraft.setScreen(new PasswordScreen())).bounds(x + 244, y + 10, 78, 20).build());

        this.addRenderableWidget(Button.builder(freecamLabel(), button -> {
            T7LXClient.toggleFreecam();
            button.setMessage(freecamLabel());
        }).bounds(x + 18, y + 62, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(crystalMacroLabel(), button -> {
            T7LXClient.toggleCrystalMacro();
            button.setMessage(crystalMacroLabel());
        }).bounds(x + 18, y + 95, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(autoTotemLabel(), button -> {
            T7LXClient.toggleAutoTotem();
            button.setMessage(autoTotemLabel());
        }).bounds(x + 18, y + 128, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(speedMineLabel(), button -> {
            T7LXClient.toggleSpeedMine();
            button.setMessage(speedMineLabel());
        }).bounds(x + 18, y + 161, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(anchorMacroLabel(), button -> {
            AnchorMacro.toggle();
            button.setMessage(anchorMacroLabel());
        }).bounds(x + 18, y + 194, panelWidth - 36, 27).build());

        this.addRenderableWidget(Button.builder(Component.literal("Anchor slot: " + AnchorMacro.getAnchorSlot() + "  [-]"), button -> {
            AnchorMacro.setAnchorSlot(AnchorMacro.getAnchorSlot() == 1 ? 9 : AnchorMacro.getAnchorSlot() - 1);
            button.setMessage(Component.literal("Anchor slot: " + AnchorMacro.getAnchorSlot() + "  [-]"));
        }).bounds(x + 18, y + 227, 145, 24).build());
        this.addRenderableWidget(Button.builder(Component.literal("Anchor slot [+]"), button -> {
            AnchorMacro.setAnchorSlot(AnchorMacro.getAnchorSlot() == 9 ? 1 : AnchorMacro.getAnchorSlot() + 1);
            button.setMessage(Component.literal("Anchor slot: " + AnchorMacro.getAnchorSlot() + "  [+]"));
        }).bounds(x + 177, y + 227, 145, 24).build());

        this.addRenderableWidget(Button.builder(Component.literal("Glowstone slot: " + AnchorMacro.getGlowstoneSlot() + "  [-]"), button -> {
            AnchorMacro.setGlowstoneSlot(AnchorMacro.getGlowstoneSlot() == 1 ? 9 : AnchorMacro.getGlowstoneSlot() - 1);
            button.setMessage(Component.literal("Glowstone slot: " + AnchorMacro.getGlowstoneSlot() + "  [-]"));
        }).bounds(x + 18, y + 256, 145, 24).build());
        this.addRenderableWidget(Button.builder(Component.literal("Glowstone slot [+]"), button -> {
            AnchorMacro.setGlowstoneSlot(AnchorMacro.getGlowstoneSlot() == 9 ? 1 : AnchorMacro.getGlowstoneSlot() + 1);
            button.setMessage(Component.literal("Glowstone slot: " + AnchorMacro.getGlowstoneSlot() + "  [+]"));
        }).bounds(x + 177, y + 256, 145, 24).build());

        this.addRenderableWidget(new AbstractSliderButton(
                x + 18, y + 293, panelWidth - 36, 20,
                Component.literal("Anchor CPS: " + AnchorMacro.getCps()),
                (AnchorMacro.getCps() - 1) / 14.0) {
            @Override
            protected void updateMessage() {
                this.setMessage(Component.literal("Anchor CPS: " + (1 + (int) Math.round(this.value * 14.0))));
            }

            @Override
            protected void applyValue() {
                AnchorMacro.setCps(1 + (int) Math.round(this.value * 14.0));
            }
        });

        if (showCrystalCpsSlider) {
            this.addRenderableWidget(new AbstractSliderButton(
                    x + 18, y + 326, panelWidth - 36, 20,
                    Component.literal("Crystal CPS: " + T7LXClient.getCrystalCps()),
                    (T7LXClient.getCrystalCps() - 1) / 39.0) {
                @Override
                protected void updateMessage() {
                    this.setMessage(Component.literal("Crystal CPS: " + (1 + (int) Math.round(this.value * 39.0))));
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
        int x = (this.width - 340) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;
        boolean onCrystalOption = mouseX >= x + 18 && mouseX <= x + 322
                && mouseY >= y + 95 && mouseY <= y + 122;
        if (event.button() == 1 && onCrystalOption) {
            showCrystalCpsSlider = !showCrystalCpsSlider;
            this.clearWidgets();
            this.init();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static Component anchorMacroLabel() {
        return Component.literal("Anchor Macro: " + (AnchorMacro.isEnabled() ? "ON" : "OFF") + " (hold right-click)");
    }

    private static Component speedMineLabel() {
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
        graphics.text(this.font, "One glowstone charge per anchor",
                x + 18, y + 358, 0xFFB7D5F2, true);
        graphics.text(this.font, "RIGHT SHIFT  -  CLOSE MENU",
                this.width / 2 - this.font.width("RIGHT SHIFT  -  CLOSE MENU") / 2,
                y + 388, 0xFF8AA9C8, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
