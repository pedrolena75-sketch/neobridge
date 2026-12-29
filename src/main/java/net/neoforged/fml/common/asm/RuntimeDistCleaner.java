/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.common.asm;

/**
 * Ponte: o FML usa isto para limpar do bytecode o que e so de um lado (cliente/servidor). No NeoBridge esse
 * trabalho e do JarPatcher e do proprio Fabric.
 */
public final class RuntimeDistCleaner {
   private RuntimeDistCleaner() {}
}
