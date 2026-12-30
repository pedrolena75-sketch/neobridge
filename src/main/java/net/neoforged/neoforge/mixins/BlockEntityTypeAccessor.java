/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.mixins;

import java.util.Set;
import net.minecraft.world.level.block.Block;
public interface BlockEntityTypeAccessor {
    void neoforge$setValidBlocks(Set<Block> validBlocks);
}
