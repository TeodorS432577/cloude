package pl.pvphud.gui;

import java.text.Normalizer;
import java.util.Locale;

/** Wyszukiwanie bez rozróżniania wielkości liter i polskich znaków („zbroja” = „ZBRÓJA” = „zbroja”). */
public final class Search {
    private Search() {
    }

    public static String normalize(String s) {
        String lower = s.toLowerCase(Locale.ROOT).replace('ł', 'l');
        return Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}", "").trim();
    }

    /** query musi być już znormalizowane. */
    public static boolean contains(String text, String query) {
        return normalize(text).contains(query);
    }
}
