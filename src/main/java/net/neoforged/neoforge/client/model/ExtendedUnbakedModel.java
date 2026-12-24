/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model;

import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.util.context.ContextMap;

/**
 * Base interface for unbaked models that wish to support the NeoForge-added {@code bake} method
 * that receives {@linkplain #fillAdditionalProperties(ContextMap.Builder) additional properties}.
 */
public interface ExtendedUnbakedModel extends UnbakedModel {
    @Deprecated
    @Override
    default BakedModel bake(TextureSlots textures, ModelBaker baker, ModelState modelState, boolean useAmbientOcclusion, boolean usesBlockLight, ItemTransforms itemTransforms) {
       return (BakedModel)dev.neobridge.runtime.LateLink.stub(BakedModel.class, this, ExtendedUnbakedModel.class, "net/neoforged/neoforge/client/model/ExtendedUnbakedModel", "bake");
    }

    // Re-abstract the extended version
    // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
    // Fica como metodo proprio, para o nome nao sair da API.
    BakedModel bake(TextureSlots textures, ModelBaker baker, ModelState modelState, boolean useAmbientOcclusion, boolean usesBlockLight, ItemTransforms itemTransforms, ContextMap additionalProperties);
}
