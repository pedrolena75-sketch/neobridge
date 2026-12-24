package net.neoforged.neoforge.client;

public class FireworkShapeFactoryRegistry {
   private static final java.util.Map<net.minecraft.world.item.component.FireworkExplosion.Shape, net.neoforged.neoforge.client.FireworkShapeFactoryRegistry.Factory> factories = null;
   public FireworkShapeFactoryRegistry() {
   }
   public static void register(net.minecraft.world.item.component.FireworkExplosion.Shape p0, net.neoforged.neoforge.client.FireworkShapeFactoryRegistry.Factory p1) {
   }
   public static net.neoforged.neoforge.client.FireworkShapeFactoryRegistry.Factory get(net.minecraft.world.item.component.FireworkExplosion.Shape p0) {
      return (net.neoforged.neoforge.client.FireworkShapeFactoryRegistry.Factory)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.FireworkShapeFactoryRegistry.Factory.class, null, FireworkShapeFactoryRegistry.class, "net/neoforged/neoforge/client/FireworkShapeFactoryRegistry", "get");
   }

   public interface Factory {
      public abstract void build(net.minecraft.client.particle.FireworkParticles.Starter p0, boolean p1, boolean p2, int[] p3, int[] p4);
   }
}
