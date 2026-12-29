/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.ApiStatus;

/**
 * No NeoForge isto junta os ingredientes dos mods aos codecs da vanilla. Aqui quem o faz e a Fabric API, dentro dos
 * proprios codecs do Ingredient (o CustomIngredientBridge liga-lhe os nossos), por isso ja chegam prontos.
 */
@ApiStatus.Internal
public class IngredientCodecs {
   public static Codec<Ingredient> codec(Codec<Ingredient> vanillaCodec) {
      return vanillaCodec;
   }

   public static StreamCodec<RegistryFriendlyByteBuf, Ingredient> streamCodec(StreamCodec<RegistryFriendlyByteBuf, Ingredient> vanillaCodec) {
      return vanillaCodec;
   }

   public static StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> optionalStreamCodec(
      StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> vanillaCodec
   ) {
      return vanillaCodec;
   }
}
