package com.aesirdonate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;

import javax.annotation.Nullable;

/**
 * Tek bir aktif animasyon tutar. Yeni bağış gelince eskisi kapanır,
 * yenisi başlar. Aynı anda iki animasyon çakışmaz.
 */
public final class DonationAnimation {

	/** Animasyonun ekranda kalma süresi (ms). */
	private static final long DURATION_MS = 4_000L;

	@Nullable
	private static Donation active;
	private static long startedAt;

	private DonationAnimation() {
	}

	public static void play(Donation donation) {
		active = donation;
		startedAt = System.currentTimeMillis();
		playSound(donation.tier());
	}

	@Nullable
	public static Donation getActive() {
		if (active == null) {
			return null;
		}
		if (System.currentTimeMillis() - startedAt > DURATION_MS) {
			active = null;
			return null;
		}
		return active;
	}

	/** 0.0 - 1.0 arası ilerleme. Fade in/out için. */
	public static float progress() {
		long elapsed = System.currentTimeMillis() - startedAt;
		return Math.min(1.0f, Math.max(0.0f, elapsed / (float) DURATION_MS));
	}

	private static void playSound(DonationTier tier) {
		Minecraft client = Minecraft.getInstance();
		client.execute(() ->
				client.getSoundManager().play(SimpleSoundInstance.forUI(tier.sound, 1.0f))
		);
	}
}
