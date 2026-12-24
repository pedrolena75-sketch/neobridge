package net.neoforged.fml.loading.progress;

/** Ponte: a barra de progresso do arranque do FML. No NeoBridge o arranque e do Fabric; isto nao desenha nada. */
public class ProgressMeter {
   private final String name;

   public ProgressMeter(String name) {
      this.name = name;
   }

   public String name() {
      return this.name;
   }

   public void setAbsolute(int value) {}

   public void setAbsolute(String label) {}

   public void label(String label) {}

   public void complete() {}
}
