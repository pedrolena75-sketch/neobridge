/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.resources.ResourceLocation;

public interface IModelProviderExtension {
    default ResourceLocation modLocation(String modelPath) {
        return ResourceLocation.fromNamespaceAndPath(net.neoforged.fml.ModLoadingContext.get().getActiveNamespace(), modelPath);
    }

    default ResourceLocation mcLocation(String modelPath) {
        return ResourceLocation.withDefaultNamespace(modelPath);
    }

    private ModelProvider self() {
        return (ModelProvider) this;
    }
}
