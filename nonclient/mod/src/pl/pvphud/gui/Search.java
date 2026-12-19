package pl.pvphud.gui;

import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.Locale;

public final class Search {
   private Search() {
   }

   public static String normalize(String s) {
      String lower = s.toLowerCase(Locale.ROOT).replace('ł', 'l');
      return Normalizer.normalize(lower, Form.NFD).replaceAll("\\p{M}", "").trim();
   }

   public static boolean contains(String text, String query) {
      return normalize(text).contains(query);
   }
}
