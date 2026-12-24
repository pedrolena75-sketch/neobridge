package net.neoforged.fml.earlydisplay;

/** Ponte: as cores do ecra de arranque do FML. No NeoBridge quem desenha o arranque e o Fabric. */
public record ColourScheme(Colour background, Colour foreground) {
   public static final ColourScheme BLACK = new ColourScheme(new Colour(0, 0, 0), new Colour(255, 255, 255));

   public record Colour(int red, int green, int blue) {
      public float redf() {
         return this.red / 255.0F;
      }

      public float greenf() {
         return this.green / 255.0F;
      }

      public float bluef() {
         return this.blue / 255.0F;
      }
   }
}
