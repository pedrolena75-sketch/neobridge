package net.neoforged.neoforge.network.negotiation;

public class NetworkComponentNegotiator {
   public NetworkComponentNegotiator() {
   }
   public static net.neoforged.neoforge.network.negotiation.NegotiationResult negotiate(java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p0, java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p1) {
      return null;
   }
   private static java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> buildDisabledOptionalComponents(java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p0, java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p1) {
      return null;
   }
   public static java.util.Optional<net.neoforged.neoforge.network.negotiation.NetworkComponentNegotiator.ComponentNegotiationResult> validateComponent(net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent p0, net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent p1, java.lang.String p2) {
      return null;
   }

   public final static class ComponentNegotiationResult {
      private boolean success;
      private net.minecraft.network.chat.Component failureReason;
      public ComponentNegotiationResult(boolean p0, net.minecraft.network.chat.Component p1) {
         this.success = p0;
         this.failureReason = p1;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public boolean success() {
         return false;
      }
      public net.minecraft.network.chat.Component failureReason() {
         return null;
      }
   }
}
