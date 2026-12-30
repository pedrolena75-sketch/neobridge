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
   /** O mod ja recebeu o ModConfigEvent.Loading: antes disso nao se lhe diz que o config mudou. */
   public volatile boolean neobridge$announced;

   public ModConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container, String fileName) {
      this.type = type;
      this.spec = spec;
      this.container = container;
      this.fileName = fileName;
   }

   public ModConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container) {
      this(type, spec, container, String.format(Locale.ROOT, "%s-%s.toml", container.getModId(), type.extension()));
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

   /** Do Forge: os valores lidos do ficheiro. */
   public com.electronwill.nightconfig.core.CommentedConfig getConfigData() {
      return this.spec instanceof net.neoforged.neoforge.common.ModConfigSpec s ? s.neobridge$snapshot() : null;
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
