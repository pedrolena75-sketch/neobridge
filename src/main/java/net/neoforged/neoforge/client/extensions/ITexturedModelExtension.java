/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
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
       return (TexturedModel)dev.neobridge.runtime.LateLink.stub(TexturedModel.class, this, ITexturedModelExtension.class, "net/neoforged/neoforge/client/extensions/ITexturedModelExtension", "updateTemplate");
    }

    private TexturedModel self() {
        return (TexturedModel) this;
    }

    interface Provider {
        /**
         * Returns a new provider which mutates the backing {@link ModelTemplate}
         */
        default TexturedModel.Provider updateTemplate(UnaryOperator<ModelTemplate> modifier) {
           return (TexturedModel.Provider)dev.neobridge.runtime.LateLink.stub(TexturedModel.Provider.class, this, ITexturedModelExtension.Provider.class, "net/neoforged/neoforge/client/extensions/ITexturedModelExtension$Provider", "updateTemplate");
        }

        private TexturedModel.Provider self() {
            return (TexturedModel.Provider) this;
        }
    }
}
