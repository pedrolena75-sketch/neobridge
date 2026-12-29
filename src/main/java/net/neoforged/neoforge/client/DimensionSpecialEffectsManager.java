/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * Manager for {@link DimensionSpecialEffects} instances.
 * <p>
 * Provides a lookup by dimension type.
 */
public final class DimensionSpecialEffectsManager {

    /**
     * Finds the {@link DimensionSpecialEffects} for a given dimension type, or the default if none is registered.
     */
    public static DimensionSpecialEffects getForType(ResourceLocation type) {
        return DimensionSpecialEffects.EFFECTS.getOrDefault(type, DimensionSpecialEffects.EFFECTS.get(BuiltinDimensionTypes.OVERWORLD_EFFECTS));
    }

    /** O evento escreve direto no mapa da vanilla, que e o que o jogo consulta. */
    @ApiStatus.Internal
    public static void init() {
        ModLoader.postEventWrapContainerInModOrder(new RegisterDimensionSpecialEffectsEvent());
    }

    private DimensionSpecialEffectsManager() {}
}
