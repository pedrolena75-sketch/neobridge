package net.neoforged.neoforge.client;

public final class ClientTooltipFlag implements net.minecraft.world.item.TooltipFlag {
   private boolean advanced;
   private boolean creative;
   private boolean shiftDown;
   private boolean controlDown;
   private boolean altDown;
   public ClientTooltipFlag(boolean p0, boolean p1, boolean p2, boolean p3, boolean p4) {
      this.advanced = p0;
      this.creative = p1;
      this.shiftDown = p2;
      this.controlDown = p3;
      this.altDown = p4;
   }
   public boolean isAdvanced() {
      return this.advanced;
   }
   public boolean isCreative() {
      return this.creative;
   }
   public boolean hasControlDown() {
      return this.controlDown;
   }
   public boolean hasShiftDown() {
      return this.shiftDown;
   }
   public boolean hasAltDown() {
      return this.altDown;
   }
   public static net.minecraft.world.item.TooltipFlag of(net.minecraft.world.item.TooltipFlag p0) {
      return new ClientTooltipFlag(p0.isAdvanced(), p0.isCreative(), net.minecraft.client.gui.screens.Screen.hasShiftDown(), net.minecraft.client.gui.screens.Screen.hasControlDown(), net.minecraft.client.gui.screens.Screen.hasAltDown());
   }
   public final java.lang.String toString() {
      return "ClientTooltipFlag[advanced=" + this.advanced + ", creative=" + this.creative + ", shiftDown=" + this.shiftDown + ", controlDown=" + this.controlDown + ", altDown=" + this.altDown + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.advanced, this.creative, this.shiftDown, this.controlDown, this.altDown);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ClientTooltipFlag other && java.util.Objects.equals(this.advanced, other.advanced) && java.util.Objects.equals(this.creative, other.creative) && java.util.Objects.equals(this.shiftDown, other.shiftDown) && java.util.Objects.equals(this.controlDown, other.controlDown) && java.util.Objects.equals(this.altDown, other.altDown);
   }
   public boolean advanced() {
      return this.advanced;
   }
   public boolean creative() {
      return this.creative;
   }
   public boolean shiftDown() {
      return this.shiftDown;
   }
   public boolean controlDown() {
      return this.controlDown;
   }
   public boolean altDown() {
      return this.altDown;
   }
}
