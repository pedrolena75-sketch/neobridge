/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import java.util.Map;
import net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;

public class CreateSpecialBlockRendererEvent extends Event {
   private final Map<Block, Unbaked> map;

   public CreateSpecialBlockRendererEvent(Map<Block, Unbaked> map) {
      this.map = map;
   }

   public void register(Block block, Unbaked renderer) {
      this.map.put(block, renderer);
   }
}
