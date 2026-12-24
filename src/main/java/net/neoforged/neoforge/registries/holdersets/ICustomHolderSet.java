/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries.holdersets;

import net.minecraft.core.HolderSet;

/**
 * Interface for mods' custom holderset types
 */
public interface ICustomHolderSet<T> extends HolderSet<T> {
    /**
     * {@return HolderSetType registered to {@link ForgeRegistries.HOLDER_SET_TYPES}}
     */
    HolderSetType type();

    // No NeoForge isto chega por heranca: eles fazem patch ao HolderSet do vanilla para implementar o
    // IHolderSetExtension, onde o SerializationType esta declarado. Sem esse patch, o nome tem de ser qualificado.
    @Override
    default net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType serializationType() {
        return net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType.OBJECT;
    }
}
