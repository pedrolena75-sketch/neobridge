/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.util;

import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;

public final class FriendlyByteBufUtil {
   private FriendlyByteBufUtil() {
   }

   public static byte[] writeCustomData(Consumer<RegistryFriendlyByteBuf> dataWriter, RegistryAccess registryAccess) {
      RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
      try {
         dataWriter.accept(buf);
         buf.readerIndex(0);
         byte[] data = new byte[buf.readableBytes()];
         buf.readBytes(data);
         return data;
      } finally {
         buf.release();
      }
   }
}
