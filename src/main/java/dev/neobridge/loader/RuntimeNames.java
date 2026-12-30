package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.nio.file.Path;
import java.util.Arrays;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.mappingio.tree.MappingTree;
import net.fabricmc.mappingio.tree.MemoryMappingTree;
import org.objectweb.asm.Type;

/**
 * Traduz nomes Mojang de campos/metodos (usados por reflexao em mods NeoForge) para os nomes de execucao.
 * Em desenvolvimento a execucao ja usa nomes Mojang; em producao usa-se o mesmo mapeamento do remapeador.
 */
public final class RuntimeNames {
   private static final java.util.regex.Pattern INTERMEDIARY_NAME = java.util.regex.Pattern.compile(
      "\\b(?:net[./]minecraft[./])?class_\\d+(?:\\$class_\\d+)*\\b|\\b(?:method|field|comp)_\\d+\\b"
   );
   private static final java.util.Map<String, String> READABLE = new java.util.concurrent.ConcurrentHashMap<>();
   private static final java.util.Map<String, String> FIELDS = new java.util.concurrent.ConcurrentHashMap<>();
   private static final java.util.Map<String, String> METHODS = new java.util.concurrent.ConcurrentHashMap<>();
   /**
    * A arvore do jogo inteiro (dezenas de MB) so faz falta para nomes ainda nao vistos, quase todos no arranque: fica
    * numa SoftReference, que o GC liberta quando a memoria aperta, e os resultados ficam nos mapas acima.
    */
   private static java.lang.ref.SoftReference<MemoryMappingTree> tree = new java.lang.ref.SoftReference<>(null);
   private static boolean failed;

   private RuntimeNames() {
   }

   private static synchronized MappingTree tree() {
      MemoryMappingTree t = tree.get();
      if (t == null && !failed) {
         FabricLoader fabric = FabricLoader.getInstance();
         if ("named".equals(fabric.getMappingResolver().getCurrentRuntimeNamespace())) {
            failed = true;
            return null;
         }

         try {
            long start = System.nanoTime();
            Path cache = fabric.getGameDir().resolve(".neobridge");
            String mc = fabric.getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
            t = Mappings.load(cache, mc);
            tree = new java.lang.ref.SoftReference<>(t);
            NeoBridge.LOG.info("Mapeamentos para reflexao carregados em {} ms", (System.nanoTime() - start) / 1_000_000L);
         } catch (Exception e) {
            failed = true;
            NeoBridge.LOG.warn("Nao foi possivel carregar mapeamentos para reflexao", e);
         }
      }

      return t;
   }

   /** O nome que uma classe do jogo tem aqui, com pontos; o mesmo se nao for do jogo. */
   public static String type(String mojName) {
      MappingTree t = mojName.startsWith("net.minecraft.") || mojName.startsWith("com.mojang.blaze3d.") ? tree() : null;
      MappingTree.ClassMapping cls = t == null ? null : t.getClass(mojName.replace('.', '/'), t.getNamespaceId(Mappings.MOJMAP));
      String name = cls == null ? null : cls.getName(t.getNamespaceId(Mappings.INTERMEDIARY));
      return name == null ? mojName : name.replace('/', '.');
   }

   public static String field(Class<?> owner, String mojName) {
      String key = owner.getName() + '#' + mojName;
      String cached = FIELDS.get(key);
      if (cached == null) {
         cached = lookupField(owner, mojName);
         FIELDS.put(key, cached);
      }

      return cached;
   }

   /** A classe, as maes dela e as interfaces todas, da mais proxima para a mais distante. */
   private static java.util.Set<Class<?>> supertypes(Class<?> start) {
      java.util.Set<Class<?>> out = new java.util.LinkedHashSet<>();
      for (Class<?> c = start; c != null; c = c.getSuperclass()) {
         out.add(c);
      }

      for (Class<?> c = start; c != null; c = c.getSuperclass()) {
         for (Class<?> itf : c.getInterfaces()) {
            out.addAll(supertypes(itf));
         }
      }

      return out;
   }

   private static String lookupField(Class<?> owner, String mojName) {
      MappingTree t = tree();
      if (t == null) {
         return mojName;
      }

      int src = t.getNamespaceId(Mappings.INTERMEDIARY);
      int dst = t.getNamespaceId(Mappings.MOJMAP);
      for (Class<?> c : supertypes(owner)) {
         MappingTree.ClassMapping cls = t.getClass(c.getName().replace('.', '/'), src);
         if (cls != null) {
            for (MappingTree.FieldMapping f : cls.getFields()) {
               if (mojName.equals(f.getName(dst)) && f.getName(src) != null) {
                  return f.getName(src);
               }
            }
         }
      }

      return mojName;
   }

   /**
    * Troca os nomes intermediarios de um texto (net.minecraft.class_1792, class_1793, method_7909, field_8037) pelos
    * nomes Mojang, para mensagens que as pessoas leem (log, /neobridge). Em desenvolvimento ja sao nomes Mojang.
    */
   public static String readable(String text) {
      // as classes NeoForge do NeoBridge aparecem relocadas (dev.neobridge.nf.net.neoforged...): mostra-se o nome NeoForge
      text = Relocation.readable(text);
      if (text == null || !INTERMEDIARY_NAME.matcher(text).find()) {
         return text;
      }

      MappingTree t = tree();
      if (t == null) {
         return text;
      }

      return INTERMEDIARY_NAME.matcher(text)
         .replaceAll(m -> java.util.regex.Matcher.quoteReplacement(READABLE.computeIfAbsent(m.group(), name -> readableName(t, name))));
   }

   /** Os numeros intermediarios sao unicos no jogo inteiro: basta procurar o primeiro que coincide. */
   private static String readableName(MappingTree t, String name) {
      int src = t.getNamespaceId(Mappings.INTERMEDIARY);
      int dst = t.getNamespaceId(Mappings.MOJMAP);
      boolean isClass = name.contains("class_");
      boolean qualified = name.startsWith("net");
      boolean slashes = name.indexOf('/') >= 0;
      String internal = name.replace('.', '/');
      for (MappingTree.ClassMapping c : t.getClasses()) {
         String from = c.getName(src);
         if (from == null) {
            continue;
         }

         if (isClass) {
            String to = c.getName(dst);
            if (to != null && (qualified ? from.equals(internal) : from.endsWith("/" + name) || from.endsWith("$" + name))) {
               if (!qualified) {
                  return to.substring(Math.max(to.lastIndexOf('/'), to.lastIndexOf('$')) + 1);
               }

               return slashes ? to : to.replace('/', '.');
            }
         } else {
            for (MappingTree.FieldMapping f : c.getFields()) {
               if (name.equals(f.getName(src)) && f.getName(dst) != null) {
                  return f.getName(dst);
               }
            }

            for (MappingTree.MethodMapping m : c.getMethods()) {
               if (name.equals(m.getName(src)) && m.getName(dst) != null) {
                  return m.getName(dst);
               }
            }
         }
      }

      return name;
   }

   public static String method(Class<?> owner, String mojName, Class<?>... params) {
      String key = owner.getName() + '#' + mojName + Arrays.toString(params);
      String cached = METHODS.get(key);
      if (cached == null) {
         cached = lookupMethod(owner, mojName, params);
         METHODS.put(key, cached);
      }

      return cached;
   }

   private static String lookupMethod(Class<?> owner, String mojName, Class<?>... params) {
      MappingTree t = tree();
      if (t == null) {
         return mojName;
      }

      int src = t.getNamespaceId(Mappings.INTERMEDIARY);
      int dst = t.getNamespaceId(Mappings.MOJMAP);
      String argDesc = "(" + String.join("", Arrays.stream(params).map(Type::getDescriptor).toList()) + ")";
      for (Class<?> c : supertypes(owner)) {
         MappingTree.ClassMapping cls = t.getClass(c.getName().replace('.', '/'), src);
         if (cls != null) {
            for (MappingTree.MethodMapping m : cls.getMethods()) {
               String desc = m.getDesc(src);
               // sem nome intermediario: e uma sobreposicao, o nome esta na classe que declarou o metodo primeiro
               if (mojName.equals(m.getName(dst)) && m.getName(src) != null && desc != null && desc.startsWith(argDesc)) {
                  return m.getName(src);
               }
            }
         }
      }

      return mojName;
   }
}
