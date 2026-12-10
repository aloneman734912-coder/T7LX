package com.t7lx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;

public final class DonutSmpScreen extends Screen {
    private static final int BLUE = 0xFF39A9FF;
    private static final int PANEL = 0xF20B1424;
    private boolean autoOneMs;
    private boolean freeTenM;
    private boolean showChunkSlider;
    private boolean confirmClear;
    private int chunks = 1;

    public DonutSmpScreen() {
        super(Component.literal("DONUTSMP"));
    }

    @Override
    protected void init() {
        int panelWidth = 340;
        int panelHeight = 250;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        this.addRenderableWidget(Button.builder(autoLabel(), button -> {
            autoOneMs = !autoOneMs;
            button.setMessage(autoLabel());
        }).bounds(x + 20, y + 58, 300, 28).build());

        this.addRenderableWidget(Button.builder(freeLabel(), button -> {
            freeTenM = !freeTenM;
            button.setMessage(freeLabel());
        }).bounds(x + 20, y + 94, 300, 28).build());

        this.addRenderableWidget(Button.builder(Component.literal("Destroy World  (right-click: options)"), button -> {
            if (!canClearWorld()) {
                confirmClear = false;
                return;
            }
            confirmClear = true;
            this.clearWidgets();
            this.init();
        }).bounds(x + 20, y + 130, 300, 28).build());

        if (showChunkSlider) {
            this.addRenderableWidget(new AbstractSliderButton(
                    x + 20, y + 166, 300, 20,
                    Component.literal("Chunk columns: " + chunks),
                    (chunks - 1) / 19.0) {
                @Override
                protected void updateMessage() {
                    chunks = 1 + (int) Math.round(this.value * 19.0);
                    this.setMessage(Component.literal("Chunk columns: " + chunks));
                }

                @Override
                protected void applyValue() {
                    chunks = 1 + (int) Math.round(this.value * 19.0);
                }
            });
        }

        if (confirmClear) {
            this.addRenderableWidget(Button.builder(Component.literal("CONFIRM CLEAR " + chunks + " CHUNKS"), button -> {
                clearChunkColumns(Minecraft.getInstance(), chunks);
                confirmClear = false;
                this.clearWidgets();
                this.init();
            }).bounds(x + 20, y + (showChunkSlider ? 194 : 166), 300, 22).build());
        }

        this.addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new PasswordScreen())).bounds(x + 120, y + 218, 100, 20).build());
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int x = (this.width - 340) / 2;
        int y = (this.height - 250) / 2;
        boolean onDestroyButton = mouseX >= x + 20 && mouseX <= x + 320
                && mouseY >= y + 130 && mouseY <= y + 158;
        if (event.button() == 1 && onDestroyButton) {
            showChunkSlider = !showChunkSlider;
            confirmClear = false;
            this.clearWidgets();
            this.init();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private Component autoLabel() {
        return Component.literal("Auto 1ms: " + (autoOneMs ? "ON" : "OFF"));
    }

    private Component freeLabel() {
        return Component.literal("Free 10m: " + (freeTenM ? "ON" : "OFF"));
    }

    private boolean canClearWorld() {
        Minecraft client = Minecraft.getInstance();
        return client.player != null && client.level != null && client.gameMode != null
                && client.hasSingleplayerServer()
                && client.gameMode.getPlayerMode() == GameType.CREATIVE;
    }

    private static void clearChunkColumns(Minecraft client, int count) {
        if (client.player == null || client.level == null || client.gameMode == null
                || !client.hasSingleplayerServer()
                || client.gameMode.getPlayerMode() != GameType.CREATIVE) {
            return;
        }

        int chunkX = Math.floorDiv(client.player.blockPosition().getX(), 16);
        int chunkZ = Math.floorDiv(client.player.blockPosition().getZ(), 16);
        int minY = client.level.getMinY();
        int maxY = client.level.getMaxY();

        // Clear the selected number of adjacent chunk columns, starting at the
        // player's current chunk and moving along +X. Each /fill stays within
        // Minecraft's 32,768-block command limit.
        for (int offset = 0; offset < count; offset++) {
            int x1 = (chunkX + offset) * 16;
            int x2 = x1 + 15;
            int z1 = chunkZ * 16;
            int z2 = z1 + 15;
            for (int y1 = minY; y1 < maxY; y1 += 128) {
                int y2 = Math.min(maxY - 1, y1 + 127);
                client.player.connection.sendCommand(
                        "fill " + x1 + " " + y1 + " " + z1 + " "
                                + x2 + " " + y2 + " " + z2 + " minecraft:air");
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = 340;
        int panelHeight = 250;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;
        graphics.fill(x, y, x + panelWidth, y + panelHeight, PANEL);
        graphics.fill(x, y, x + panelWidth, y + 3, BLUE);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        String title = "DONUTSMP";
        graphics.text(this.font, title, this.width / 2 - this.font.width(title) / 2,
                y + 18, 0xFFFFFFFF, true);
        String note = canClearWorld()
                ? "Creative single-player only • clears chunk columns along +X"
                : "World clearing is locked outside single-player Creative";
        graphics.text(this.font, note, this.width / 2 - this.font.width(note) / 2,
                y + 42, 0xFFB7D5F2, true);
        if (!canClearWorld() && confirmClear) {
            graphics.text(this.font, "Open a Creative single-player world first",
                    x + 20, y + 194, 0xFFFF7777, true);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
