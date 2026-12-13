package com.aesirdonate;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import javax.annotation.Nullable;

/**
 * Bağış kademeleri. 1.000'in altı gösterilmez.
 * Renkler ARGB: 0xAARRGGBB
 */
public enum DonationTier {
    LOW(1_001L, 100_000L, 0xFF55FF55, "Düşük Miktar", SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST),
    RICH(100_001L, 500_000L, 0xFFFFA500, "Zengin", SoundEvents.ENTITY_CREEPER_PRIMED),
    PRIME(500_001L, 1_000_000L, 0xFFFFFF55, "Prime", SoundEvents.ITEM_TOTEM_USE),
    ULTRA(1_000_001L, Long.MAX_VALUE, 0xFFFF3333, "Ultra", SoundEvents.ENTITY_WARDEN_SONIC_BOOM);

    public final long min;
    public final long max;
    public final int color;
    public final String label;
    public final SoundEvent sound;

    DonationTier(long min, long max, int color, String label, SoundEvent sound) {
        this.min = min;
        this.max = max;
        this.color = color;
        this.label = label;
        this.sound = sound;
    }

    @Nullable
    public static DonationTier of(long amount) {
        for (DonationTier tier : values()) {
            if (amount >= tier.min && amount <= tier.max) {
                return tier;
            }
        }
        return null;
    }
}
