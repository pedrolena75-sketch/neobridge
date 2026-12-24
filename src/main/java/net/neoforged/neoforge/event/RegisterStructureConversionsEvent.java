package net.neoforged.neoforge.event;

public class RegisterStructureConversionsEvent extends net.neoforged.bus.api.Event {
   private java.util.Map<java.lang.String, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion> map;
   public RegisterStructureConversionsEvent(java.util.Map<java.lang.String, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion> p0) {
      this.map = p0;
   }
   public void register(java.lang.String p0, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion p1) {
   }
}
