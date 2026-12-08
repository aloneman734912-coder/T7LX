package com.t7lx;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.phys.BlockHitResult;

/** Hold right-click to place, fully charge, and detonate respawn anchors. */
public final class AnchorMacro {
    private enum Stage { PLACE, WAIT_FOR_ANCHOR, CHARGE, WAIT_FOR_CHARGE, DETONATE, WAIT_FOR_DETONATION, WAIT_FOR_NEXT_TARGET }
    private static boolean enabled;
    private static int anchorSlot = 1;
    private static int glowstoneSlot = 2;
    private static Stage stage = Stage.PLACE;
    private static BlockPos anchorPos;
    private static int ticks;

    private AnchorMacro() {}

    public static boolean isEnabled() { return enabled; }
    public static int getAnchorSlot() { return anchorSlot; }
    public static int getGlowstoneSlot() { return glowstoneSlot; }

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
            if (!enabled || client.player == null || client.screen != null || !client.options.keyUse.isDown()) {
                reset();
            }
            return;
        }

        int anchorIndex = anchorSlot - 1;
        int glowstoneIndex = glowstoneSlot - 1;
        if (anchorIndex == glowstoneIndex) return;

        switch (stage) {
            case PLACE -> {
                if (!(client.hitResult instanceof BlockHitResult hit)) return;
                BlockPos target = hit.getBlockPos().relative(hit.getDirection());
                if (!client.level.getBlockState(target).canBeReplaced()) return;
                if (!client.player.getInventory().getItem(anchorIndex).is(Items.RESPAWN_ANCHOR)) return;
                select(client, anchorIndex);
                anchorPos = target;
                client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
                client.player.swing(InteractionHand.MAIN_HAND);
                stage = Stage.WAIT_FOR_ANCHOR;
                ticks = 0;
            }
            case WAIT_FOR_ANCHOR -> {
                if (anchorPos != null && client.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
                    select(client, glowstoneIndex);
                    stage = Stage.CHARGE;
                    ticks = 0;
                } else if (++ticks > 10) {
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
                if (!(client.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(anchorPos)) return;
                if (!client.player.getInventory().getItem(glowstoneIndex).is(Items.GLOWSTONE)) return;
                select(client, glowstoneIndex);
                client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
                client.player.swing(InteractionHand.MAIN_HAND);
                stage = Stage.WAIT_FOR_CHARGE;
                ticks = 0;
            }
            case WAIT_FOR_CHARGE -> {
                var state = anchorPos == null ? null : client.level.getBlockState(anchorPos);
                if (state == null || !state.is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                } else if (state.getValue(RespawnAnchorBlock.CHARGE) >= 4) {
                    select(client, anchorIndex);
                    stage = Stage.DETONATE;
                    ticks = 0;
                } else if (++ticks > 10) {
                    stage = Stage.CHARGE;
                }
            }
            case DETONATE -> {
                if (anchorPos == null || !client.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                    return;
                }
                if (!(client.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(anchorPos)) return;
                select(client, anchorIndex);
                client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
                client.player.swing(InteractionHand.MAIN_HAND);
                stage = Stage.WAIT_FOR_DETONATION;
                ticks = 0;
            }
            case WAIT_FOR_DETONATION -> {
                if (anchorPos == null || !client.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
                    stage = Stage.WAIT_FOR_NEXT_TARGET;
                    anchorPos = null;
                } else if (++ticks > 12) {
                    stage = Stage.DETONATE;
                }
            }
            case WAIT_FOR_NEXT_TARGET -> {
                if (client.hitResult instanceof BlockHitResult hit && anchorPos != null
                        && !hit.getBlockPos().equals(anchorPos)) {
                    stage = Stage.PLACE;
                    anchorPos = null;
                } else if (anchorPos == null && client.hitResult instanceof BlockHitResult) {
                    stage = Stage.PLACE;
                }
            }
        }
    }

    private static void select(Minecraft client, int slot) {
        client.player.getInventory().setSelectedSlot(slot);
    }

    private static void reset() {
        stage = Stage.PLACE;
        anchorPos = null;
        ticks = 0;
    }
}
