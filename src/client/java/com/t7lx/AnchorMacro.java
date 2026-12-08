package com.t7lx;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Hold right-click to place one anchor, add one glowstone, and detonate it. */
public final class AnchorMacro {
    private enum Stage { PLACE, WAIT_FOR_ANCHOR, CHARGE, WAIT_FOR_CHARGE, DETONATE, WAIT_FOR_DETONATION, WAIT_FOR_NEXT_TARGET }
    private static boolean enabled;
    private static int anchorSlot = 1;
    private static int glowstoneSlot = 2;
    private static int cps = 15;
    private static Stage stage = Stage.PLACE;
    private static BlockPos anchorPos;
    private static int ticks;
    private static long nextActionNanos;

    private AnchorMacro() {}

    public static boolean isEnabled() { return enabled; }
    public static int getAnchorSlot() { return anchorSlot; }
    public static int getGlowstoneSlot() { return glowstoneSlot; }
    public static int getCps() { return cps; }

    public static void setCps(int value) {
        cps = Math.max(1, Math.min(15, value));
    }

    public static void toggle() {
        enabled = !enabled;
        reset();
    }

    public static void setAnchorSlot(int slot) {
        anchorSlot = Math.max(1, Math.min(9, slot));
        reset();
    }

    public static void setGlowstoneSlot(int slot) {
        glowstoneSlot = Math.max(1, Math.min(9, slot));
        reset();
    }

    public static void tick(Minecraft client) {
        if (!enabled || client.player == null || client.level == null || client.gameMode == null
                || client.screen != null || !client.options.keyUse.isDown()) {
            if (!enabled || client.player == null || client.screen != null || !client.options.keyUse.isDown()) reset();
            return;
        }

        int anchorIndex = anchorSlot - 1;
        if (!client.player.getInventory().getItem(anchorIndex).is(Items.RESPAWN_ANCHOR)) return;

        switch (stage) {
            case PLACE -> {
                if (!(client.hitResult instanceof BlockHitResult hit) || !ready()) return;
                BlockPos target = hit.getBlockPos().relative(hit.getDirection());
                if (!client.level.getBlockState(target).canBeReplaced()) return;
                select(client, anchorIndex);
                anchorPos = target;
                client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
                client.player.swing(InteractionHand.MAIN_HAND);
                acted();
                stage = Stage.WAIT_FOR_ANCHOR;
                ticks = 0;
            }
            case WAIT_FOR_ANCHOR -> {
                if (anchorPos != null && client.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.CHARGE;
                    ticks = 0;
                } else if (++ticks > 12) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                }
            }
            case CHARGE -> {
                if (anchorPos == null || !client.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                    return;
                }
                int glowIndex = findGlowstone(client);
                if (glowIndex < 0 || !ready()) return;
                glowstoneSlot = glowIndex + 1;
                select(client, glowIndex);
                client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, anchorHit());
                client.player.swing(InteractionHand.MAIN_HAND);
                acted();
                stage = Stage.WAIT_FOR_CHARGE;
                ticks = 0;
            }
            case WAIT_FOR_CHARGE -> {
                var state = anchorPos == null ? null : client.level.getBlockState(anchorPos);
                if (state == null || !state.is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                } else if (state.getValue(RespawnAnchorBlock.CHARGE) > 0) {
                    stage = Stage.DETONATE;
                    ticks = 0;
                } else if (++ticks > 12) {
                    stage = Stage.CHARGE;
                }
            }
            case DETONATE -> {
                if (anchorPos == null || !client.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                    return;
                }
                if (!ready()) return;
                select(client, anchorIndex);
                client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, anchorHit());
                client.player.swing(InteractionHand.MAIN_HAND);
                acted();
                stage = Stage.WAIT_FOR_DETONATION;
                ticks = 0;
            }
            case WAIT_FOR_DETONATION -> {
                if (anchorPos == null || !client.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.WAIT_FOR_NEXT_TARGET;
                } else if (++ticks > 12) {
                    stage = Stage.DETONATE;
                }
            }
            case WAIT_FOR_NEXT_TARGET -> {
                if (client.hitResult instanceof BlockHitResult hit && anchorPos != null
                        && !hit.getBlockPos().equals(anchorPos)) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                }
            }
        }
    }

    private static int findGlowstone(Minecraft client) {
        var inventory = client.player.getInventory();
        int preferred = glowstoneSlot - 1;
        if (inventory.getItem(preferred).is(Items.GLOWSTONE)) return preferred;
        for (int i = 0; i < 9; i++) {
            if (inventory.getItem(i).is(Items.GLOWSTONE)) return i;
        }
        return -1;
    }

    private static BlockHitResult anchorHit() {
        return new BlockHitResult(Vec3.atCenterOf(anchorPos).add(0.0, 0.5, 0.0), Direction.UP, anchorPos, false);
    }

    private static boolean ready() {
        return System.nanoTime() >= nextActionNanos;
    }

    private static void acted() {
        nextActionNanos = System.nanoTime() + 1_000_000_000L / cps;
    }

    private static void select(Minecraft client, int slot) {
        client.player.getInventory().setSelectedSlot(slot);
    }

    private static void reset() {
        stage = Stage.PLACE;
        anchorPos = null;
        ticks = 0;
        nextActionNanos = 0L;
    }
}
