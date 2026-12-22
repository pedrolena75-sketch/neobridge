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

   public ModConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container, String fileName) {
      this.type = type;
      this.spec = spec;
      this.container = container;
      this.fileName = fileName;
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

   public Path getFullPath() {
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
