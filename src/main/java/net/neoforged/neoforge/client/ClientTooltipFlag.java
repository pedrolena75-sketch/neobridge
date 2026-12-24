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
      return false;
   }
   public boolean hasShiftDown() {
      return false;
   }
   public boolean hasAltDown() {
      return false;
   }
   public static net.minecraft.world.item.TooltipFlag of(net.minecraft.world.item.TooltipFlag p0) {
      return (net.minecraft.world.item.TooltipFlag)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.TooltipFlag.class, null, ClientTooltipFlag.class, "net/neoforged/neoforge/client/ClientTooltipFlag", "of");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ClientTooltipFlag.class, "net/neoforged/neoforge/client/ClientTooltipFlag", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public boolean advanced() {
      return false;
   }
   public boolean creative() {
      return false;
   }
   public boolean shiftDown() {
      return false;
   }
   public boolean controlDown() {
      return false;
   }
   public boolean altDown() {
      return false;
   }
}
