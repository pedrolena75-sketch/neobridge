/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.extensions;

import java.util.function.UnaryOperator;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TexturedModel;

public interface ITexturedModelExtension {
    /**
     * Returns a new textured model holding the modified {@link ModelTemplate}
     */
    default TexturedModel updateTemplate(UnaryOperator<ModelTemplate> modifier) {
        return new TexturedModel(self().getMapping(), modifier.apply(self().getTemplate()));
    }

    private TexturedModel self() {
        return (TexturedModel) this;
    }

    interface Provider {
        /**
         * Returns a new provider which mutates the backing {@link ModelTemplate}
         */
        default TexturedModel.Provider updateTemplate(UnaryOperator<ModelTemplate> modifier) {
            return block -> {
                TexturedModel model = self().get(block);
                return new TexturedModel(model.getMapping(), modifier.apply(model.getTemplate()));
            };
        }

        private TexturedModel.Provider self() {
            return (TexturedModel.Provider) this;
        }
    }
}
