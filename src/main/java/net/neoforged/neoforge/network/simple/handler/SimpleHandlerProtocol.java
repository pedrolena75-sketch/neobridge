/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.simple.handler;

import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.simple.BaseProtocol;
import net.neoforged.neoforge.network.simple.SimpleConnection;

public interface SimpleHandlerProtocol<BUF extends FriendlyByteBuf, BASE>
   extends BaseProtocol<SimpleHandlerFlow<BUF, BASE>, SimpleHandlerProtocol<BUF, BASE>>, SimpleConnection<BASE> {
}
