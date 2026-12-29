/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlParser;
import dev.neobridge.NeoBridge;
import dev.neobridge.config.ConfigWatcher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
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
   private IConfigSpec.ILoadedConfig loaded;
   private boolean open;
   private String lastText;

   /** Os valores de agora; {@code path} nulo se vieram de um servidor. */
   public record neobridge$Loaded(CommentedConfig config, Path path, ModConfig modConfig) implements IConfigSpec.ILoadedConfig {
      @Override
      public void save() {
         this.modConfig.neobridge$save();
      }
   }

   public ModConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container, String fileName) {
      this.type = type;
      this.spec = spec;
      this.container = container;
      this.fileName = fileName;
      this.open = type != ModConfig.Type.SERVER;
      spec.validateSpec(this);
   }

   private static CommentedConfig parse(String text) {
      CommentedConfig config = TomlFormat.newConfig(LinkedHashMap::new); // a ordem do ficheiro conta
      new TomlParser().parse(new java.io.StringReader(dev.neobridge.loader.Toml.withoutBom(text)), config, com.electronwill.nightconfig.core.io.ParsingMode.REPLACE);
      return config;
   }

   private void write(Path to, CommentedConfig config) throws IOException {
      String text = TomlFormat.instance().createWriter().writeToString(config);
      this.lastText = text;
      Files.createDirectories(to.getParent());
      Files.writeString(to, text);
   }

   private void accept(CommentedConfig config, Path from) {
      this.file = from;
      this.loaded = new neobridge$Loaded(config, from, this);
      this.spec.acceptConfig(this.loaded);
   }

   public synchronized void neobridge$load(Path from) throws IOException {
      CommentedConfig config = null;
      if (Files.exists(from)) {
         this.lastText = Files.readString(from);
         try {
            config = parse(this.lastText);
         } catch (ParsingException e) {
            Path copy = from.resolveSibling(from.getFileName() + ".bak");
            Files.copy(from, copy, StandardCopyOption.REPLACE_EXISTING);
            NeoBridge.LOG.error("A config {} nao se consegue ler; guardei-a em {} e fiz uma nova", from, copy.getFileName(), e);
         }
      }

      boolean fresh = config == null;
      if (fresh) {
         config = TomlFormat.newConfig(LinkedHashMap::new);
      }

      if (fresh || !this.spec.isCorrect(config)) {
         this.spec.correct(config);
         this.write(from, config);
      }

      this.accept(config, from);
      ConfigWatcher.watch(this, from);
   }

   /** Valores mandados pelo servidor: ficam so na memoria. */
   public synchronized void neobridge$loadSynced(byte[] contents) {
      CommentedConfig config = parse(new String(contents, StandardCharsets.UTF_8));
      if (!this.spec.isCorrect(config)) {
         this.spec.correct(config);
      }

      this.accept(config, null);
   }

   public boolean neobridge$synced() {
      return this.loaded != null && this.file == null;
   }

   /** Uma config de servidor so esta aberta dentro de um mundo. */
   public boolean neobridge$open() {
      return this.loaded != null && this.open;
   }

   public void neobridge$open(boolean open) {
      this.open = open;
   }

   public byte[] neobridge$bytes() {
      return TomlFormat.instance().createWriter().writeToString(this.loaded.config()).getBytes(StandardCharsets.UTF_8);
   }

   /** Grava os valores de agora e avisa o mod, como o LoadedConfig do NeoForge. */
   public void neobridge$save() {
      synchronized (this) {
         if (this.loaded == null) {
            return;
         }

         if (this.file != null) {
            try {
               this.write(this.file, this.loaded.config());
            } catch (IOException e) {
               NeoBridge.LOG.error("Nao consegui gravar a config {}", this.file, e);
            }
         }
      }

      dev.neobridge.NeoModManager.postConfig(this, new net.neoforged.fml.event.config.ModConfigEvent.Reloading(this));
   }

   /** Alguem mexeu no ficheiro com o jogo aberto. */
   public void neobridge$fileChanged(Path changed) {
      synchronized (this) {
         try {
            if (!changed.equals(this.file) || !Files.exists(changed)) {
               return;
            }

            String text = Files.readString(changed);
            if (text.isBlank() || text.equals(this.lastText)) {
               return; // fomos nos a gravar, ou o editor ainda vai a meio
            }

            this.lastText = text;
            CommentedConfig config = parse(text);
            if (!this.spec.isCorrect(config)) {
               this.spec.correct(config);
               this.write(changed, config);
            }

            this.accept(config, changed);
         } catch (IOException | RuntimeException e) {
            NeoBridge.LOG.warn("A config {} mudou mas nao se consegue ler; ficam os valores de antes", changed, e);
            return;
         }
      }

      dev.neobridge.NeoModManager.postConfig(this, new net.neoforged.fml.event.config.ModConfigEvent.Reloading(this));
   }

   public ModConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container) {
      this(type, spec, container, container.getModId() + "-" + type.extension() + ".toml");
   }

   public IConfigSpec.ILoadedConfig getLoadedConfig() {
      return this.loaded;
   }

   /** Do Forge. */
   public CommentedConfig getConfigData() {
      return this.loaded == null ? CommentedConfig.inMemory() : this.loaded.config();
   }

   /** Do Forge. */
   public void save() {
      this.neobridge$save();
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
