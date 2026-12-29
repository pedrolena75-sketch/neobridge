/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.data.event;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

// Nunca disparado: a geracao de dados nao corre dentro do jogo.
public class GatherDataEvent extends Event implements IModBusEvent {
   private final ModContainer modContainer;

   public GatherDataEvent(ModContainer mc) {
      this.modContainer = mc;
   }

   public ModContainer getModContainer() {
      return this.modContainer;
   }

   public Set<String> getMods() {
      return Set.of();
   }

   public DataGenerator getGenerator() {
      throw ExistingFileHelper.unsupported();
   }

   public ExistingFileHelper getExistingFileHelper() {
      throw ExistingFileHelper.unsupported();
   }

   public CompletableFuture<HolderLookup.Provider> getLookupProvider() {
      throw ExistingFileHelper.unsupported();
   }

   public boolean includeServer() {
      return false;
   }

   public boolean includeClient() {
      return false;
   }

   public boolean includeDev() {
      return false;
   }

   public boolean includeReports() {
      return false;
   }
}
