package net.neoforged.neoforge.common.loot;

public class LootModifierManager extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener {
   private static final com.google.gson.Gson GSON = null;
   public static final org.apache.logging.log4j.Logger LOGGER = null;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.common.loot.IGlobalLootModifier> registeredLootModifiers;
   private static final java.lang.String folder = null;
   public LootModifierManager() {
      super((com.google.gson.Gson)null, (java.lang.String)null);
   }
   protected java.util.Map<net.minecraft.resources.ResourceLocation, com.google.gson.JsonElement> prepare(net.minecraft.server.packs.resources.ResourceManager p0, net.minecraft.util.profiling.ProfilerFiller p1) {
      return null;
   }
   protected void apply(java.util.Map<net.minecraft.resources.ResourceLocation, com.google.gson.JsonElement> p0, net.minecraft.server.packs.resources.ResourceManager p1, net.minecraft.util.profiling.ProfilerFiller p2) {
   }
   public java.util.Collection<net.neoforged.neoforge.common.loot.IGlobalLootModifier> getAllLootMods() {
      return null;
   }
}
