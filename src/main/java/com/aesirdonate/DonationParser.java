package com.aesirdonate;

import javax.annotation.Nullable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DonationParser {

    /*
     * Örnek: "3000000 DuckTe53 hesabından alındı!"
     * Gruplar: 1 = miktar, 2 = oyuncu adı
     * Sunucunun gerçek bağış mesajı farklıysa sadece bu regex'i değiştir.
     */
    private static final Pattern DONATION = Pattern.compile(
            "(\\d[\\d.,]*)\\s+(\\S+)\\s+hesabından alındı"
    );

    private DonationParser() {
    }

    @Nullable
    public static Donation parse(String raw) {
        String clean = clean(raw);
        Matcher m = DONATION.matcher(clean);
        if (!m.find()) {
            return null;
        }

        long amount;
        try {
            amount = Long.parseLong(m.group(1).replaceAll("[.,]", ""));
        } catch (NumberFormatException e) {
            return null;
        }

        DonationTier tier = DonationTier.of(amount);
        if (tier == null) {
            return null;
        }

        return new Donation(m.group(2), amount, tier);
    }

    /** Özel glyph'leri, biçim kodlarını ve fazla boşlukları temizler. */
    private static String clean(String s) {
        return s
                .replaceAll("[\\uE000-\\uF8FF]", "")   // private-use glyph (rank/ikon)
                .replaceAll("§.", "")                  // biçim kodları (renk vb.)
                .replaceAll("\\s+", " ")
                .trim();
    }
}
