/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.loot;

import com.google.gson.JsonElement;
import dev.neobridge.loot.GlobalLootModifiers;
import java.util.Collection;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;

/** So para quem pergunta quais ha: quem os le e aplica e o GlobalLootModifiers. */
public class LootModifierManager extends SimpleJsonResourceReloadListener<JsonElement> {
   public LootModifierManager() {
      super(ExtraCodecs.JSON, FileToIdConverter.json("loot_modifiers"));
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager manager, ProfilerFiller profiler) {
   }

   public Collection<IGlobalLootModifier> getAllLootMods() {
      return GlobalLootModifiers.all();
   }
}
