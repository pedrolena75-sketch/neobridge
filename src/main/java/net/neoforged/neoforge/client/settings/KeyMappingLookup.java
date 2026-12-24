package net.neoforged.neoforge.client.settings;

public class KeyMappingLookup {
   private static final java.util.EnumMap<net.neoforged.neoforge.client.settings.KeyModifier, java.util.Map<com.mojang.blaze3d.platform.InputConstants.Key, java.util.Collection<net.minecraft.client.KeyMapping>>> map = null;
   public KeyMappingLookup() {
   }
   public java.util.List<net.minecraft.client.KeyMapping> getAll(com.mojang.blaze3d.platform.InputConstants.Key p0) {
      return (java.util.List<net.minecraft.client.KeyMapping>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, KeyMappingLookup.class, "net/neoforged/neoforge/client/settings/KeyMappingLookup", "getAll");
   }
   private java.util.List<net.minecraft.client.KeyMapping> findKeybinds(com.mojang.blaze3d.platform.InputConstants.Key p0, net.neoforged.neoforge.client.settings.KeyModifier p1) {
      return (java.util.List<net.minecraft.client.KeyMapping>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, KeyMappingLookup.class, "net/neoforged/neoforge/client/settings/KeyMappingLookup", "findKeybinds");
   }
   public void put(com.mojang.blaze3d.platform.InputConstants.Key p0, net.minecraft.client.KeyMapping p1) {
   }
   public void remove(net.minecraft.client.KeyMapping p0) {
   }
   public void clear() {
   }
}
