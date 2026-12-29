/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.function.Supplier;

public class ModLoadingContext {
   private static final ThreadLocal<ModLoadingContext> CONTEXT = ThreadLocal.withInitial(ModLoadingContext::new);
   private ModContainer activeContainer;

   public static ModLoadingContext get() {
      return CONTEXT.get();
   }

   public void setActiveContainer(ModContainer container) {
      this.activeContainer = container;
   }

   public ModContainer getActiveContainer() {
      if (this.activeContainer == null) {
         throw new IllegalStateException("Nenhum mod ativo neste momento");
      } else {
         return this.activeContainer;
      }
   }

   public ModContainer neobridge$active() {
      return this.activeContainer;
   }

   public String getActiveNamespace() {
      return this.activeContainer == null ? "minecraft" : this.activeContainer.getNamespace();
   }

   /**
    * No Forge a config regista-se por aqui; no NeoForge passou para o ModContainer. Fica nos dois sitios, porque e
    * assim que quase todos os mods Forge registam a sua configuracao.
    */
   public void registerConfig(net.neoforged.fml.config.ModConfig.Type type, net.neoforged.fml.config.IConfigSpec spec) {
      if (this.activeContainer != null) {
         this.activeContainer.registerConfig(type, spec);
      }
   }

   public void registerConfig(net.neoforged.fml.config.ModConfig.Type type, net.neoforged.fml.config.IConfigSpec spec, String fileName) {
      if (this.activeContainer != null) {
         this.activeContainer.registerConfig(type, spec, fileName);
      }
   }

   public <T extends IExtensionPoint> void registerExtensionPoint(Class<T> point, Supplier<T> extension) {
      if (this.activeContainer != null) {
         this.activeContainer.registerExtensionPoint(point, extension);
      }
   }

   /** O nome do Forge para o getActiveContainer. */
   public ModContainer getContainer() {
      return this.getActiveContainer();
   }

   @SuppressWarnings("unchecked")
   public <T> T extension() {
      return (T)net.neoforged.fml.javafmlmod.FMLJavaModLoadingContext.get();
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
