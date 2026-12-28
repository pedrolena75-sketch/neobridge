package net.neoforged.neoforge.event;

public class RegisterStructureConversionsEvent extends net.neoforged.bus.api.Event {
   private java.util.Map<java.lang.String, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion> map;
   public RegisterStructureConversionsEvent(java.util.Map<java.lang.String, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion> p0) {
      this.map = p0;
   }
   public void register(java.lang.String p0, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion p1) {
      com.google.common.base.Preconditions.checkArgument(p0.toLowerCase(java.util.Locale.ROOT).equals(p0), "O id da estrutura tem de estar em minusculas: %s", p0);
      if (this.map.putIfAbsent(p0, p1) != null) {
         throw new IllegalArgumentException("Conversao registada duas vezes: " + p0);
      }
   }
}
