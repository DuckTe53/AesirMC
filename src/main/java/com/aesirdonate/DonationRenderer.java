package com.aesirdonate;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/**
 * Sade ekran çerçevesi:
 *  - üstte bağış türü (renkli)
 *  - ortada oyuncu kafası + isim
 *  - altta miktar
 *
 * NOT: Oyuncu kafası çizimi sürüme göre değişebilir. Kafa çizimi
 * drawPlayerHead() içinde izole edildi.
 */
public final class DonationRenderer {

    private static final int BOX_W = 200;
    private static final int BOX_H = 64;
    private static final int BORDER = 2;
    private static final int HEAD = 24;
    private static final int BG = 0xCC101010;

    private DonationRenderer() {
    }

    public static void render(DrawContext ctx, float tickDelta) {
        Donation d = DonationAnimation.getActive();
        if (d == null) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer font = client.textRenderer;
        int screenW = client.getWindow().getScaledWidth();
        int x = (screenW - BOX_W) / 2;
        int y = 40;

        int alpha = fadeAlpha(DonationAnimation.progress());
        int border = withAlpha(d.tier().color, alpha);
        int bg = withAlpha(BG, alpha);

        // Arka plan ve çerçeve
        ctx.fill(x, y, x + BOX_W, y + BOX_H, bg);
        ctx.fill(x, y, x + BOX_W, y + BORDER, border);
        ctx.fill(x, y + BOX_H - BORDER, x + BOX_W, y + BOX_H, border);
        ctx.fill(x, y, x + BORDER, y + BOX_H, border);
        ctx.fill(x + BOX_W - BORDER, y, x + BOX_W, y + BOX_H, border);

        // Üstte bağış türü
        int labelW = font.getWidth(d.tier().label);
        ctx.drawTextWithShadow(font, Text.literal(d.tier().label),
                x + (BOX_W - labelW) / 2, y + 4, border);

        // Kafa + isim
        int headX = x + 10;
        int headY = y + 22;
        drawPlayerHead(ctx, d.player(), headX, headY, HEAD);
        ctx.drawTextWithShadow(font, Text.literal(d.player()),
                headX + HEAD + 6, y + 22, 0xFFFFFFFF);

        // Altta miktar
        String amount = formatAmount(d.amount()) + "$";
        int amountW = font.getWidth(amount);
        ctx.drawTextWithShadow(font, Text.literal(amount),
                x + BOX_W - amountW - 10, y + 40, 0xFFFFFF55);
    }

    private static void drawPlayerHead(DrawContext ctx, String name, int x, int y, int size) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null) {
            ctx.fill(x, y, x + size, y + size, 0xFF444444);
            return;
        }
        var entry = client.getNetworkHandler().getPlayerListEntry(name);
        if (entry == null) {
            ctx.fill(x, y, x + size, y + size, 0xFF444444);
            return;
        }
        // Skin yüzü: 8x8 bölgesi, 8x8 hat katmanıyla birlikte
        var texture = entry.getSkinTextures().texture();
        ctx.drawTexture(texture, x, y, size, size, 8f, 8f, 8, 8, 64, 64);
        ctx.drawTexture(texture, x, y, size, size, 40f, 8f, 8, 8, 64, 64);
    }

    private static String formatAmount(long amount) {
        if (amount >= 1_000_000) {
            return String.format("%.1fM", amount / 1_000_000.0);
        }
        if (amount >= 1_000) {
            return String.format("%.1fK", amount / 1_000.0);
        }
        return String.valueOf(amount);
    }

    private static int fadeAlpha(float progress) {
        // İlk %10 fade in, son %20 fade out
        float a;
        if (progress < 0.1f) {
            a = progress / 0.1f;
        } else if (progress > 0.8f) {
            a = (1.0f - progress) / 0.2f;
        } else {
            a = 1.0f;
        }
        return (int) (Math.max(0f, Math.min(1f, a)) * 255);
    }

    private static int withAlpha(int argb, int alpha) {
        return (alpha << 24) | (argb & 0x00FFFFFF);
    }
}
