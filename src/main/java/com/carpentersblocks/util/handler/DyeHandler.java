package com.carpentersblocks.util.handler;

import javax.annotation.Nullable;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * Dyes, found by the dye tags (1.12.2 used the ore dictionary).
 */
public final class DyeHandler {

    /** Each dye's firework color, by dye id: 26.4's DyeColor holds no colors. */
    private static final int[] FIREWORK_COLORS = { 0xF0F0F0, 0xEB8844, 0xC354CD, 0x6689D3, 0xDECF2A, 0x41CD34, 0xD88198,
        0x434343, 0xABABAB, 0x287697, 0x7B2FBE, 0x253192, 0x51301A, 0x3B511A, 0xB3312C, 0x1E1B1B };

    private DyeHandler() {}

    /**
     * Gets a dye color's firework color as 0xRRGGBB.
     */
    public static int getFireworkColor(DyeColor color) {
        return FIREWORK_COLORS[color.getId()];
    }

    @Nullable
    public static DyeColor getDyeColor(ItemStack itemStack) {
        return itemStack.isEmpty() ? null : DyeColor.getColor(itemStack);
    }

    /**
     * Returns true if ItemStack is a dye.
     */
    public static boolean isDye(ItemStack itemStack, boolean allowWhite) {
        DyeColor color = getDyeColor(itemStack);
        return color != null && (allowWhite || color != DyeColor.WHITE);
    }

    /**
     * Gets a dye's color as 0xRRGGBB (1.12.2 dyed with the firework colors), or white.
     */
    public static int getColor(ItemStack itemStack) {
        DyeColor color = getDyeColor(itemStack);
        return color == null ? 0xFFFFFF : getFireworkColor(color);
    }

}
