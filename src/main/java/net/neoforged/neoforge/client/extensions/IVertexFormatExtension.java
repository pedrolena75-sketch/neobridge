/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.extensions;

import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormatElement.Usage;
import java.util.List;

public interface IVertexFormatExtension {
   List<VertexFormatElement> getElements();

   default boolean hasPosition() {
      return this.getElements().stream().anyMatch(e -> e.usage() == Usage.POSITION);
   }

   default boolean hasNormal() {
      return this.getElements().stream().anyMatch(e -> e.usage() == Usage.NORMAL);
   }

   default boolean hasColor() {
      return this.getElements().stream().anyMatch(e -> e.usage() == Usage.COLOR);
   }

   default boolean hasUV(int which) {
      for (VertexFormatElement e : this.getElements()) {
         if (e.usage() == Usage.UV && e.index() == which) {
            return true;
         }
      }

      return false;
   }
}
