/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import dev.neobridge.NeoBridge;
import dev.neobridge.config.ConfigIO;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforgespi.language.IModInfo;

public class ModContainer {
   private final String modId;
   private final String displayName;
   private final String version;
   private final String description;
   private final IEventBus eventBus;
   private final List<ModConfig> configs = new ArrayList<>();

   public ModContainer(String modId, String displayName, String version, String description, IEventBus eventBus) {
      this.modId = modId;
      this.displayName = displayName;
      this.version = version;
      this.description = description;
      this.eventBus = eventBus;
   }

   public final String getModId() {
      return this.modId;
   }

   public final String getNamespace() {
      return this.modId;
   }

   public String neobridge$displayName() {
      return this.displayName;
   }

   public String neobridge$version() {
      return this.version;
   }

   public IEventBus getEventBus() {
      return this.eventBus;
   }

   public IModInfo getModInfo() {
      return new net.neoforged.fml.loading.moddiscovery.ModInfo(this.modId, this.displayName, this.description, this.version);
   }

   public void registerConfig(ModConfig.Type type, IConfigSpec configSpec) {
      this.registerConfig(type, configSpec, String.format(Locale.ROOT, "%s-%s.toml", this.modId, type.extension()));
   }

   public void registerConfig(ModConfig.Type type, IConfigSpec configSpec, String fileName) {
      this.addConfig(new ModConfig(type, configSpec, this, fileName));
   }

   public void addConfig(ModConfig config) {
      this.configs.add(config);
      // como no NeoForge: as outras so se leem depois do registo, que ha valores por omissao que usam itens do mod
      if (config.getType() == ModConfig.Type.STARTUP) {
         this.neobridge$load(config);
      }
   }

   public void neobridge$load(ModConfig config) {
      if (config.getSpec() instanceof ModConfigSpec spec) {
         try {
            ConfigIO.loadOrCreate(spec, config.getFullPath());
         } catch (Exception e) {
            NeoBridge.LOG.error("Falha ao ler config {} de {}; usando valores padrao", new Object[]{config.getFileName(), this.modId, e});
         }
      }
   }

   public List<ModConfig> neobridge$configs() {
      return Collections.unmodifiableList(this.configs);
   }

   /** Pontos de extensao que o mod regista (ex.: o IConfigScreenFactory, que o Mod Menu usa no botao de configurar). */
   private final java.util.Map<Class<?>, Supplier<?>> extensionPoints = new java.util.concurrent.ConcurrentHashMap<>();

   public <T extends IExtensionPoint> void registerExtensionPoint(Class<? extends T> point, Supplier<T> extension) {
      this.extensionPoints.put(point, extension);
   }

   public <T extends IExtensionPoint> void registerExtensionPoint(Class<? extends T> point, T extension) {
      this.extensionPoints.put(point, () -> extension);
   }

   @SuppressWarnings("unchecked")
   public <T> Optional<T> getCustomExtension(Class<T> point) {
      Supplier<?> extension = this.extensionPoints.get(point);
      return extension == null ? Optional.empty() : Optional.ofNullable((T)extension.get());
   }

   @Override
   public String toString() {
      return "ModContainer[" + this.modId + "]";
   }

   public void registerDisplayTest(IExtensionPoint.DisplayTest test) {
      this.registerDisplayTest(() -> test);
   }

   public void registerDisplayTest(Supplier<IExtensionPoint.DisplayTest> test) {
      this.registerExtensionPoint(IExtensionPoint.DisplayTest.class, test);
   }

   public void registerDisplayTest(String version, java.util.function.BiPredicate<String, Boolean> remoteVersionTest) {
      this.registerDisplayTest(new IExtensionPoint.DisplayTest(version, remoteVersionTest));
   }

   public void registerDisplayTest(Supplier<String> version, java.util.function.BiPredicate<String, Boolean> remoteVersionTest) {
      this.registerDisplayTest(new IExtensionPoint.DisplayTest(version, remoteVersionTest));
   }
}
