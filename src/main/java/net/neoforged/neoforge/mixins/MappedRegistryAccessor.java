/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.mixins;

import java.util.Map;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
public interface MappedRegistryAccessor<T> {
    Map<ResourceKey<T>, RegistrationInfo> neoforge$getRegistrationInfos();
}
