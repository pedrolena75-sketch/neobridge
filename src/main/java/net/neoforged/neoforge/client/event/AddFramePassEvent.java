/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class AddFramePassEvent extends Event {
   private final FrameGraphBuilder builder;
   private final LevelTargetBundle bundle;
   private final Set<String> addedNames = new HashSet<>();

   @Internal
   public AddFramePassEvent(FrameGraphBuilder builder, LevelTargetBundle bundle) {
      this.builder = builder;
      this.bundle = bundle;
   }

   public FramePass createPass(ResourceLocation rl) {
      String name = rl.toString();
      if (!this.addedNames.add(name)) {
         throw new IllegalArgumentException("Cannot create a frame pass with a duplicate name: " + name);
      } else {
         return this.builder.addPass(name);
      }
   }

   public LevelTargetBundle getBundle() {
      return this.bundle;
   }
}
