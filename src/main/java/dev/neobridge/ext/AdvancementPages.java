package dev.neobridge.ext;

/** Em que pagina de separadores esta o ecra de progressos. */
public final class AdvancementPages {
   /** 8 em cima, 8 em baixo e 5 de cada lado (AdvancementTabType). */
   public static final int PER_PAGE = 26;
   public static int current;
   public static int last;

   private AdvancementPages() {
   }

   public static void turn(int by) {
      current = Math.max(0, Math.min(last, current + by));
   }
}
