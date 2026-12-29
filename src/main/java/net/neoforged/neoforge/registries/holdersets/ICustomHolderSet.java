/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries.holdersets;

import net.minecraft.core.HolderSet;
import net.neoforged.neoforge.common.extensions.IHolderSetExtension;

/**
 * Interface for mods' custom holderset types
 */
public interface ICustomHolderSet<T> extends HolderSet<T> {
    /**
     * {@return HolderSetType registered to {@link ForgeRegistries.HOLDER_SET_TYPES}}
     */
    HolderSetType type();

    // Nao e @Override: o serializationType() so existe no HolderSet remendado pelo NeoForge.
    // No Fabric chega-lhe pelo mixin que faz HolderSet implementar IHolderSetExtension.
    default IHolderSetExtension.SerializationType serializationType() {
        return IHolderSetExtension.SerializationType.OBJECT;
    }

   /** Novo no 1.21.4. As listas daqui resolvem-se quando sao lidas. */
   @Override
   default boolean isBound() {
      return true;
   }
}
