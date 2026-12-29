/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforgespi.language;

import java.util.List;
import java.util.Optional;

/** Um pedaco do neoforge.mods.toml. */
public interface IConfigurable {
   <T> Optional<T> getConfigElement(String... key);

   List<? extends IConfigurable> getConfigList(String... key);
}
