/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.loot;

public class LootModifierManager extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener {
   private static final com.google.gson.Gson GSON = null;
   public static final org.apache.logging.log4j.Logger LOGGER = null;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.common.loot.IGlobalLootModifier> registeredLootModifiers;
   private static final java.lang.String folder = null;
   public LootModifierManager() {
      super((com.mojang.serialization.Codec)null, (net.minecraft.resources.FileToIdConverter)null);
   }
   protected java.util.Map<net.minecraft.resources.ResourceLocation, com.google.gson.JsonElement> prepare(net.minecraft.server.packs.resources.ResourceManager p0, net.minecraft.util.profiling.ProfilerFiller p1) {
      return (java.util.Map<net.minecraft.resources.ResourceLocation, com.google.gson.JsonElement>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, LootModifierManager.class, "net/neoforged/neoforge/common/loot/LootModifierManager", "prepare");
   }
   protected void apply(java.util.Map<net.minecraft.resources.ResourceLocation, com.google.gson.JsonElement> p0, net.minecraft.server.packs.resources.ResourceManager p1, net.minecraft.util.profiling.ProfilerFiller p2) {
   }
   public java.util.Collection<net.neoforged.neoforge.common.loot.IGlobalLootModifier> getAllLootMods() {
      return (java.util.Collection<net.neoforged.neoforge.common.loot.IGlobalLootModifier>)dev.neobridge.runtime.LateLink.stub(java.util.Collection.class, this, LootModifierManager.class, "net/neoforged/neoforge/common/loot/LootModifierManager", "getAllLootMods");
   }
   
   // Gerado para o 1.21.4: o LootModifierManager so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   protected void apply(Object prepared, net.minecraft.server.packs.resources.ResourceManager manager, net.minecraft.util.profiling.ProfilerFiller profiler) {
   }
}
