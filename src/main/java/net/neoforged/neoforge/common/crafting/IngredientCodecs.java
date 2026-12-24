/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.crafting;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class IngredientCodecs {
    public static Codec<Ingredient> codec(Codec<Ingredient> vanillaCodec) {
       return (Codec<Ingredient>)dev.neobridge.runtime.LateLink.stub(Codec.class, null, IngredientCodecs.class, "net/neoforged/neoforge/common/crafting/IngredientCodecs", "codec");
    }

    private static final int CUSTOM_INGREDIENT_MARKER = -1000;
    private static final StreamCodec<RegistryFriendlyByteBuf, ICustomIngredient> CUSTOM_INGREDIENT_CODEC = ByteBufCodecs.registry(NeoForgeRegistries.Keys.INGREDIENT_TYPES)
            .dispatch(ICustomIngredient::getType, IngredientType::streamCodec);

    public static StreamCodec<RegistryFriendlyByteBuf, Ingredient> streamCodec(StreamCodec<RegistryFriendlyByteBuf, Ingredient> vanillaCodec) {
        return new StreamCodec<>() {
            @Override
            public Ingredient decode(RegistryFriendlyByteBuf buf) {
                var readerIndex = buf.readerIndex();
                var length = buf.readVarInt();
                if (length == CUSTOM_INGREDIENT_MARKER) {
                    return CUSTOM_INGREDIENT_CODEC.decode(buf).toVanilla();
                } else {
                    buf.readerIndex(readerIndex);
                    return vanillaCodec.decode(buf);
                }
            };

            @Override
            public void encode(RegistryFriendlyByteBuf buf, Ingredient ingredient) {
            }
        };
    }

    public static StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> optionalStreamCodec(StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> vanillaCodec) {
        return new StreamCodec<>() {
            @Override
            public Optional<Ingredient> decode(RegistryFriendlyByteBuf buf) {
                var readerIndex = buf.readerIndex();
                var length = buf.readVarInt();
                if (length == CUSTOM_INGREDIENT_MARKER) {
                    return Optional.of(CUSTOM_INGREDIENT_CODEC.decode(buf).toVanilla());
                } else {
                    buf.readerIndex(readerIndex);
                    return vanillaCodec.decode(buf);
                }
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, Optional<Ingredient> ingredient) {
            }
        };
    }
}
