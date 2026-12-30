package net.neoforged.neoforge.registries;

public class RegistryManager {
   private static final org.slf4j.Logger LOGGER = null;
   private static final org.slf4j.Marker REGISTRIES = null;
   private static java.util.Set<net.minecraft.resources.ResourceLocation> pendingModdedRegistries;
   private static java.util.Set<net.minecraft.resources.ResourceLocation> vanillaRegistryKeys;
   private static java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.RegistrySnapshot> vanillaSnapshot;
   private static java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.RegistrySnapshot> frozenSnapshot;
   private static java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<?>>, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.datamaps.DataMapType<?, ?>>> dataMaps;
   public static final io.netty.util.AttributeKey<java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.Collection<net.minecraft.resources.ResourceLocation>>> ATTRIBUTE_KNOWN_DATA_MAPS = null;
   /** Do Forge: os registos do jogo, vistos pela maneira dele. */
   public static final RegistryManager ACTIVE = new RegistryManager();
   public static final RegistryManager VANILLA = ACTIVE;

   @SuppressWarnings("unchecked")
   public <V> ForgeRegistry<V> getRegistry(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<V>> key) {
      return this.getRegistry(key.location());
   }

   @SuppressWarnings("unchecked")
   public <V> ForgeRegistry<V> getRegistry(net.minecraft.resources.ResourceLocation key) {
      var registry = (net.minecraft.core.Registry<V>)net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(key);
      return registry == null ? null : new ForgeRegistry<>(registry);
   }

   public RegistryManager() {
   }
   static synchronized void trackModdedRegistry(net.minecraft.resources.ResourceLocation p0) {
   }
   public static <R> net.neoforged.neoforge.registries.datamaps.DataMapType<R, ?> getDataMap(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<R>> p0, net.minecraft.resources.ResourceLocation p1) {
      return (net.neoforged.neoforge.registries.datamaps.DataMapType<R, ?>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.DataMapType.class, null, RegistryManager.class, "net/neoforged/neoforge/registries/RegistryManager", "getDataMap");
   }
   public static java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<?>>, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.datamaps.DataMapType<?, ?>>> getDataMaps() {
      return (java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<?>>, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.datamaps.DataMapType<?, ?>>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, null, RegistryManager.class, "net/neoforged/neoforge/registries/RegistryManager", "getDataMaps");
   }
   public static void postNewRegistryEvent() {
   }
   public static void initDataMaps() {
   }
   static void takeVanillaSnapshot() {
   }
   static void takeFrozenSnapshot() {
   }
   public static void revertToVanilla() {
   }
   public static void revertToFrozen() {
   }
   public static java.util.Set<net.minecraft.resources.ResourceKey<?>> applySnapshot(java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.RegistrySnapshot> p0, boolean p1, boolean p2) {
      return (java.util.Set<net.minecraft.resources.ResourceKey<?>>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, RegistryManager.class, "net/neoforged/neoforge/registries/RegistryManager", "applySnapshot");
   }
   private static <T> void applySnapshot(net.minecraft.core.MappedRegistry<T> p0, net.neoforged.neoforge.registries.RegistrySnapshot p1, java.util.Set<net.minecraft.resources.ResourceKey<?>> p2) {
   }
   public static java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.RegistrySnapshot> takeSnapshot(net.neoforged.neoforge.registries.RegistryManager.SnapshotType p0) {
      return (java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.RegistrySnapshot>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, null, RegistryManager.class, "net/neoforged/neoforge/registries/RegistryManager", "takeSnapshot");
   }
   public static java.util.List<net.neoforged.neoforge.network.payload.FrozenRegistryPayload> generateRegistryPackets(boolean p0) {
      return (java.util.List<net.neoforged.neoforge.network.payload.FrozenRegistryPayload>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, RegistryManager.class, "net/neoforged/neoforge/registries/RegistryManager", "generateRegistryPackets");
   }
   public static java.util.List<net.minecraft.resources.ResourceLocation> getRegistryNamesForSyncToClient() {
      return (java.util.List<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, RegistryManager.class, "net/neoforged/neoforge/registries/RegistryManager", "getRegistryNamesForSyncToClient");
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getVanillaRegistryKeys() {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, RegistryManager.class, "net/neoforged/neoforge/registries/RegistryManager", "getVanillaRegistryKeys");
   }
   public static void handleKnownDataMapsReply(net.neoforged.neoforge.network.payload.KnownRegistryDataMapsReplyPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static boolean isNonSyncedBuiltInRegistry(net.minecraft.core.Registry<?> p0) {
      return false;
   }

   public enum SnapshotType {
      SYNC_TO_CLIENT, FULL;
      private SnapshotType() {
      }
   }
}
