package com.t7lx;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PasswordScreen extends Screen {
    private static final String PASSWORD = "subscribetot7lxforacookie";
    private EditBox passwordInput;
    private String message = "Enter password";
    private boolean accepted;

    public PasswordScreen() {
        super(Component.literal("T7LX??"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        passwordInput = new EditBox(this.font, centerX - 110, centerY - 12, 220, 22,
                Component.literal("Password"));
        passwordInput.setMaxLength(64);
        passwordInput.setHint(Component.literal("Password"));
        this.addRenderableWidget(passwordInput);
        this.addRenderableWidget(Button.builder(Component.literal("Submit"), button -> {
            if (PASSWORD.equals(passwordInput.getValue())) {
                accepted = true;
                this.minecraft.setScreen(new DonutSmpScreen());
            } else {
                message = "Incorrect password";
                passwordInput.setValue("");
            }
        }).bounds(centerX - 50, centerY + 20, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new T7LXScreen())).bounds(centerX - 50, centerY + 48, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xD908101C);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        String title = "T7LX??";
        graphics.text(this.font, title, this.width / 2 - this.font.width(title) / 2,
                this.height / 2 - 55, 0xFFFFFFFF, true);
        graphics.text(this.font, message, this.width / 2 - this.font.width(message) / 2,
                this.height / 2 - 35, accepted ? 0xFF55DD88 : 0xFFB7D5F2, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
