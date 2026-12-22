package net.neoforged.neoforge.data.loading;

// A geracao de dados nunca corre dentro do jogo com o NeoBridge.
public final class DatagenModLoader {
   private DatagenModLoader() {
   }

   public static boolean isRunningDataGen() {
      return false;
   }
}
