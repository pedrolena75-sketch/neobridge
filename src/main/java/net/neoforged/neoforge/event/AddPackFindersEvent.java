/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event;

import dev.neobridge.NeoBridge;
import dev.neobridge.loader.LoadedJar;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class AddPackFindersEvent extends Event implements IModBusEvent {
   private final PackType packType;
   private final Consumer<RepositorySource> sources;

   public AddPackFindersEvent(PackType packType, Consumer<RepositorySource> sources) {
      this.packType = packType;
      this.sources = sources;
   }

   public void addRepositorySource(RepositorySource source) {
      this.sources.accept(source);
   }

   public PackType getPackType() {
      return this.packType;
   }

   /** Pack embutido num jar de mod NeoForge (ex.: resourcepacks/xyz dentro do mod). */
   public void addPackFinders(
      ResourceLocation packLocation, PackType packType, Component packNameDisplay, PackSource packSource, boolean alwaysActive, Pack.Position packPosition
   ) {
      if (packType != this.packType) {
         return;
      }

      for (LoadedJar jar : NeoBridge.jars()) {
         if (jar.scanned().mods().stream().noneMatch(m -> m.modId().equals(packLocation.getNamespace()))) {
            continue;
         }

         try {
            Path root = jar.root().resolve(packLocation.getPath());
            if (!Files.isDirectory(root)) {
               continue;
            }

            PackLocationInfo info = new PackLocationInfo("mod/" + packLocation, packNameDisplay, packSource, Optional.empty());
            Pack.ResourcesSupplier supplier = new PathPackResources.PathResourcesSupplier(root);
            Pack.Metadata metadata = Pack.readPackMetadata(info, supplier, net.minecraft.SharedConstants.getCurrentVersion().getPackVersion(packType));
            if (metadata == null) {
               metadata = new Pack.Metadata(packNameDisplay, net.minecraft.server.packs.repository.PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of());
            }

            Pack pack = new Pack(info, supplier, metadata, new PackSelectionConfig(alwaysActive, packPosition, false));
            this.addRepositorySource(onLoad -> onLoad.accept(pack));
         } catch (Exception e) {
            NeoBridge.LOG.error("Falha ao criar pack {}", packLocation, e);
         }
      }
   }
}
