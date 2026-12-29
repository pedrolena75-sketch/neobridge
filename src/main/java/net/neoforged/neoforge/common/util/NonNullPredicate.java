/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.util;

/** Do Forge; o NeoForge nao tem. */
@FunctionalInterface
public interface NonNullPredicate<T> {
   boolean test(T value);
}
