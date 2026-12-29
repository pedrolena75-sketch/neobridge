/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.config;

import java.nio.file.Path;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.fml.ModContainer;

public class ModConfig {
   private final ModConfig.Type type;
   private final IConfigSpec spec;
   private final ModContainer container;
   private final String fileName;
   /** Ficheiro de onde vieram os valores; nulo se ainda nao foram lidos ou se vieram de um servidor. */
   private Path file;
   private boolean loaded;
   private String lastText;

   public ModConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container, String fileName) {
      this.type = type;
      this.spec = spec;
      this.container = container;
      this.fileName = fileName;
      if (spec instanceof net.neoforged.neoforge.common.ModConfigSpec values) {
         values.neobridge$config(this);
      }
   }

   public synchronized void neobridge$load(Path from) throws java.io.IOException {
      if (this.spec instanceof net.neoforged.neoforge.common.ModConfigSpec values) {
         dev.neobridge.config.ConfigIO.loadOrCreate(values, from);
         this.file = from;
         this.loaded = true;
         this.lastText = java.nio.file.Files.readString(from);
         dev.neobridge.config.ConfigWatcher.watch(this, from);
      }
   }

   /** Valores mandados pelo servidor: ficam so na memoria. */
   public synchronized void neobridge$loadSynced(byte[] contents) {
      if (this.spec instanceof net.neoforged.neoforge.common.ModConfigSpec values) {
         dev.neobridge.config.ConfigIO.load(values, dev.neobridge.loader.Toml.parse(new String(contents, java.nio.charset.StandardCharsets.UTF_8)));
         this.file = null;
         this.loaded = true;
      }
   }

   public boolean neobridge$synced() {
      return this.loaded && this.file == null;
   }

   /** Grava os valores de agora e avisa o mod, como o LoadedConfig do NeoForge. */
   public void neobridge$save() {
      synchronized (this) {
         if (!this.loaded) {
            return;
         }

         if (this.file != null) {
            try {
               String text = dev.neobridge.config.ConfigIO.write((net.neoforged.neoforge.common.ModConfigSpec)this.spec);
               this.lastText = text;
               java.nio.file.Files.createDirectories(this.file.getParent());
               java.nio.file.Files.writeString(this.file, text);
            } catch (java.io.IOException e) {
               dev.neobridge.NeoBridge.LOG.error("Nao consegui gravar a config {}", this.file, e);
            }
         }
      }

      dev.neobridge.NeoModManager.postConfig(this, new net.neoforged.fml.event.config.ModConfigEvent.Reloading(this));
   }

   /** Alguem mexeu no ficheiro com o jogo aberto. */
   public void neobridge$fileChanged(Path changed) {
      synchronized (this) {
         try {
            if (!changed.equals(this.file) || !java.nio.file.Files.exists(changed)) {
               return;
            }

            String text = java.nio.file.Files.readString(changed);
            if (text.isBlank() || text.equals(this.lastText)) {
               return; // fomos nos a gravar, ou o editor ainda vai a meio
            }

            this.lastText = text;
            dev.neobridge.config.ConfigIO.load((net.neoforged.neoforge.common.ModConfigSpec)this.spec, dev.neobridge.loader.Toml.parse(text));
         } catch (java.io.IOException | RuntimeException e) {
            dev.neobridge.NeoBridge.LOG.warn("A config {} mudou mas nao se consegue ler; ficam os valores de antes", changed, e);
            return;
         }
      }

      dev.neobridge.NeoModManager.postConfig(this, new net.neoforged.fml.event.config.ModConfigEvent.Reloading(this));
   }

   public ModConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container) {
      this(type, spec, container, container.getModId() + "-" + type.extension() + ".toml");
   }

   /** Uma copia dos valores de agora, na forma que a API do Forge da aos mods. Mudar a copia nao muda o config. */
   public com.electronwill.nightconfig.core.CommentedConfig getConfigData() {
      com.electronwill.nightconfig.core.CommentedConfig data = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
      if (this.spec instanceof net.neoforged.neoforge.common.ModConfigSpec values) {
         values.neobridge$values().forEach(value -> data.set(value.getPath(), value.get()));
      }

      return data;
   }

   public void save() {
      if (this.spec instanceof net.neoforged.neoforge.common.ModConfigSpec values) {
         values.save();
      }
   }

   public ModConfig.Type getType() {
      return this.type;
   }

   public IConfigSpec getSpec() {
      return this.spec;
   }

   public String getModId() {
      return this.container.getModId();
   }

   public String getFileName() {
      return this.fileName;
   }

   /** Os configs de servidor do NeoForge nao vivem na pasta config/ do jogo: vivem dentro do mundo, em
    * serverconfig/, para cada mundo poder afinar os mods a sua maneira. E assim que um modpack entrega as suas
    * afinacoes. Fora do jogo nao ha mundo nenhum, e entao vale a pasta config/. */
   public Path getFullPath() {
      if (this.type == ModConfig.Type.SERVER) {
         net.minecraft.server.MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
         if (server != null) {
            return server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .resolve("serverconfig")
               .resolve(this.fileName)
               .normalize();
         }
      }

      return FabricLoader.getInstance().getConfigDir().resolve(this.fileName);
   }

   public static enum Type {
      COMMON,
      CLIENT,
      SERVER,
      STARTUP;

      public String extension() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
