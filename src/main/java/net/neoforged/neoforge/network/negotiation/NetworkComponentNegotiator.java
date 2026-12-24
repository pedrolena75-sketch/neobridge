package net.neoforged.neoforge.network.negotiation;

public class NetworkComponentNegotiator {
   public NetworkComponentNegotiator() {
   }
   public static net.neoforged.neoforge.network.negotiation.NegotiationResult negotiate(java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p0, java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p1) {
      return (net.neoforged.neoforge.network.negotiation.NegotiationResult)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.negotiation.NegotiationResult.class, null, NetworkComponentNegotiator.class, "net/neoforged/neoforge/network/negotiation/NetworkComponentNegotiator", "negotiate");
   }
   private static java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> buildDisabledOptionalComponents(java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p0, java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent> p1) {
      return (java.util.List<net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, NetworkComponentNegotiator.class, "net/neoforged/neoforge/network/negotiation/NetworkComponentNegotiator", "buildDisabledOptionalComponents");
   }
   public static java.util.Optional<net.neoforged.neoforge.network.negotiation.NetworkComponentNegotiator.ComponentNegotiationResult> validateComponent(net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent p0, net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent p1, java.lang.String p2) {
      return (java.util.Optional<net.neoforged.neoforge.network.negotiation.NetworkComponentNegotiator.ComponentNegotiationResult>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, null, NetworkComponentNegotiator.class, "net/neoforged/neoforge/network/negotiation/NetworkComponentNegotiator", "validateComponent");
   }

   public final static class ComponentNegotiationResult {
      private boolean success;
      private net.minecraft.network.chat.Component failureReason;
      public ComponentNegotiationResult(boolean p0, net.minecraft.network.chat.Component p1) {
         this.success = p0;
         this.failureReason = p1;
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NetworkComponentNegotiator.ComponentNegotiationResult.class, "net/neoforged/neoforge/network/negotiation/NetworkComponentNegotiator$ComponentNegotiationResult", "toString");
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
         return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, this, NetworkComponentNegotiator.ComponentNegotiationResult.class, "net/neoforged/neoforge/network/negotiation/NetworkComponentNegotiator$ComponentNegotiationResult", "failureReason");
      }
   }
}
