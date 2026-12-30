package dev.neobridge.loader;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.mappingio.tree.MappingTree;
import net.fabricmc.tinyremapper.InputTag;
import net.fabricmc.tinyremapper.NonClassCopyMode;
import net.fabricmc.tinyremapper.OutputConsumerPath;
import net.fabricmc.tinyremapper.TinyRemapper;
import net.fabricmc.tinyremapper.OutputConsumerPath.Builder;
import net.fabricmc.tinyremapper.extension.mixin.MixinExtension;

public final class JarRemapper {
   private JarRemapper() {
   }

   /** Como o logger do tiny-remapper, sem o aviso esperado dos invokedynamic da resolucao em tempo real. */
   private static final net.fabricmc.tinyremapper.api.TrLogger LOGGER = new net.fabricmc.tinyremapper.api.TrLogger() {
      private final net.fabricmc.tinyremapper.ConsoleLogger console = new net.fabricmc.tinyremapper.ConsoleLogger();

      @Override
      public void log(net.fabricmc.tinyremapper.api.TrLogger.Level level, String message) {
         if (message.startsWith("unknown invokedynamic bsm: dev/neobridge/")) {
            return;
         }

         // servidor dedicado: mixins de cliente apontam para classes que o servidor nao tem (alvos "[]"); e esperado
         if (message.contains("in any of the targets [] or their parents")
            && net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.SERVER) {
            return;
         }

         this.console.log(level, message);
      }
   };

   public static void remap(MappingTree tree, String from, String to, List<Path> classpath, Map<Path, Path> inputs) throws IOException {
      remap(tree, from, to, classpath, inputs, Map.of());
   }

   public static void remap(MappingTree tree, String from, String to, List<Path> classpath, Map<Path, Path> inputs, Map<String, String> extraClasses)
      throws IOException {
      remap(tree, from, to, classpath, inputs, extraClasses, Map.of());
   }

   /**
    * @param extraClasses classes a renomear alem do Minecraft (as net.neoforged do NeoBridge, relocadas: ver Relocation)
    * @param extraMethods metodos de mods com nome dado a mao (os que sobrepoem metodos privados alargados: ver AtOverrides)
    */
   public static void remap(
      MappingTree tree,
      String from,
      String to,
      List<Path> classpath,
      Map<Path, Path> inputs,
      Map<String, String> extraClasses,
      Map<net.fabricmc.tinyremapper.IMappingProvider.Member, String> extraMethods
   ) throws IOException {
      net.fabricmc.tinyremapper.IMappingProvider base = Mappings.provider(tree, from, to);
      DoubleNames.Index names = new DoubleNames.Index(tree, from, to);
      TinyRemapper remapper = TinyRemapper.newRemapper(LOGGER)
         .withMappings(acceptor -> {
            base.load(acceptor);
            extraClasses.forEach(acceptor::acceptClass);
            extraMethods.forEach(acceptor::acceptMethod);
         })
         .renameInvalidLocals(true)
         .rebuildSourceFilenames(false)
         .ignoreConflicts(true)
         .extraPostApplyVisitor((cls, next) -> new DoubleNames(new KotlinMetadata(next, cls.getEnvironment().getRemapper()), cls, names))
         .extension(new MixinExtension())
         .build();

      try {
         remapper.readClassPath(classpath.toArray(Path[]::new));
         Map<Path, InputTag> tags = new LinkedHashMap<>();

         for (Path input : inputs.keySet()) {
            InputTag tag = remapper.createInputTag();
            tags.put(input, tag);
            remapper.readInputsAsync(tag, new Path[]{input});
         }

         for (Entry<Path, InputTag> e : tags.entrySet()) {
            OutputConsumerPath out = new Builder(inputs.get(e.getKey())).build();

            try {
               out.addNonClassFiles(e.getKey(), NonClassCopyMode.FIX_META_INF, remapper);
               remapper.apply(out, new InputTag[]{e.getValue()});
            } catch (Throwable var17) {
               if (out != null) {
                  try {
                     out.close();
                  } catch (Throwable var16) {
                     var17.addSuppressed(var16);
                  }
               }

               throw var17;
            }

            if (out != null) {
               out.close();
            }
         }
      } finally {
         remapper.finish();
      }
   }
}
