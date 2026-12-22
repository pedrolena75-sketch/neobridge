package dev.neobridge.loader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.mappingio.MappingReader;
import net.fabricmc.mappingio.adapter.MappingSourceNsSwitch;
import net.fabricmc.mappingio.format.MappingFormat;
import net.fabricmc.mappingio.format.proguard.ProGuardFileReader;
import net.fabricmc.mappingio.tree.MappingTree;
import net.fabricmc.mappingio.tree.MemoryMappingTree;
import net.fabricmc.mappingio.tree.MappingTree.ClassMapping;
import net.fabricmc.mappingio.tree.MappingTree.FieldMapping;
import net.fabricmc.mappingio.tree.MappingTree.MethodMapping;
import net.fabricmc.tinyremapper.IMappingProvider;
import net.fabricmc.tinyremapper.IMappingProvider.Member;

public final class Mappings {
   public static final String OFFICIAL = "official";
   public static final String INTERMEDIARY = "intermediary";
   public static final String MOJMAP = "mojmap";
   private static final String MANIFEST = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";

   private Mappings() {
   }

   public static MemoryMappingTree load(Path cacheDir, String mcVersion) throws IOException {
      MemoryMappingTree tree = new MemoryMappingTree();
      URL intermediary = findResource("mappings/mappings.tiny");
      if (intermediary == null) {
         throw new IOException("mappings/mappings.tiny (intermediary) nao encontrado no classpath");
      } else {
         try (InputStream in = intermediary.openStream()) {
            readIntermediary(new String(in.readAllBytes(), StandardCharsets.UTF_8), tree);
         }

         Path mojmapFile = cacheDir.resolve("mappings").resolve(mcVersion + "-client.txt");
         if (!Files.exists(mojmapFile)) {
            obtain(mcVersion, mojmapFile);
         }

         MemoryMappingTree proguard = new MemoryMappingTree();

         try (Reader reader = Files.newBufferedReader(mojmapFile, StandardCharsets.UTF_8)) {
            ProGuardFileReader.read(reader, "mojmap", "official", proguard);
         }

         proguard.accept(new MappingSourceNsSwitch(tree, "official"));
         fillUnobfuscated(tree);
         return tree;
      }
   }

   /**
    * O intermediary nao lista o nome de classes que ja nao sao ofuscadas (ex.: MinecraftServer); sem isto essas
    * classes e todos os seus membros ficavam fora do remapeamento intermediary -> mojmap. Membros sem nome
    * intermediary sao overrides que o tiny-remapper propaga, por isso nao sao tocados.
    */
   private static void fillUnobfuscated(MemoryMappingTree tree) {
      int i = tree.getNamespaceId(INTERMEDIARY);
      for (ClassMapping cls : tree.getClasses()) {
         if (cls.getName(i) == null) {
            cls.setDstName(cls.getSrcName(), i);
         }
      }
   }

   static void readIntermediary(String content, MemoryMappingTree tree) throws IOException {
      MappingFormat format = content.startsWith("tiny\t2\t") ? MappingFormat.TINY_2_FILE : (content.startsWith("v1\t") ? MappingFormat.TINY_FILE : null);
      if (format == null) {
         throw new IOException("Formato de mappings.tiny desconhecido: " + content.lines().findFirst().orElse(""));
      } else {
         MappingReader.read(new StringReader(content), format, tree);
      }
   }

   public static IMappingProvider provider(MappingTree tree, String from, String to) {
      int f = tree.getNamespaceId(from);
      int t = tree.getNamespaceId(to);
      if (f != -2 && t != -2) {
         return acceptor -> {
            for (ClassMapping cls : tree.getClasses()) {
               String owner = cls.getName(f);
               if (owner != null) {
                  String dstOwner = cls.getName(t);
                  if (dstOwner != null) {
                     acceptor.acceptClass(owner, dstOwner);
                  }

                  for (MethodMapping m : cls.getMethods()) {
                     String name = m.getName(f);
                     String dst = m.getName(t);
                     String desc = m.getDesc(f);
                     if (name != null && dst != null && desc != null) {
                        acceptor.acceptMethod(new Member(owner, name, desc), dst);
                     }
                  }

                  for (FieldMapping fld : cls.getFields()) {
                     String name = fld.getName(f);
                     String dst = fld.getName(t);
                     String desc = fld.getDesc(f);
                     if (name != null && dst != null && desc != null) {
                        acceptor.acceptField(new Member(owner, name, desc), dst);
                     }
                  }
               }
            }
         };
      } else {
         throw new IllegalArgumentException("Namespace inexistente: " + from + " -> " + to);
      }
   }

   private static URL findResource(String name) {
      URL url = Mappings.class.getClassLoader().getResource(name);
      if (url == null) {
         url = ClassLoader.getSystemResource(name);
      }

      if (url == null && Thread.currentThread().getContextClassLoader() != null) {
         url = Thread.currentThread().getContextClassLoader().getResource(name);
      }

      return url;
   }

   /**
    * Os mapeamentos oficiais da Mojang, so na primeira vez. Primeiro uma copia que ja esteja no PC, conferida pelo hash
    * oficial do launcher (o instalador do NeoForge guarda-a em .minecraft/libraries/net/minecraft/client); so depois a
    * internet. Sem nenhuma das duas, a mensagem diz o que fazer em vez de um ConnectException.
    */
   private static void obtain(String mcVersion, Path target) throws IOException {
      Path local = findLocalCopy(mcVersion);
      if (local != null) {
         Files.createDirectories(target.getParent());
         Files.copy(local, target, StandardCopyOption.REPLACE_EXISTING);
         NeoBridge.LOG.info("Mapeamentos Mojang de {} copiados de {} (sem precisar da internet)", mcVersion, local);
         return;
      }

      try {
         download(mcVersion, target);
      } catch (IOException e) {
         throw new IOException(
            "O NeoBridge precisa, so na primeira vez, dos mapeamentos oficiais da Mojang para " + mcVersion
               + " (cerca de 9 MB) e nao os conseguiu descarregar (" + e + "). Liga a internet e volta a abrir o jogo: depois ficam guardados.",
            e
         );
      }
   }

   /** Copia local com o tamanho e o SHA-1 que o json da versao (do launcher) indica; null se nao houver ou nao bater certo. */
   private static Path findLocalCopy(String mcVersion) {
      java.util.List<Path> roots = launcherRoots();
      String sha1 = null;
      long size = -1;
      for (Path root : roots) {
         Path json = root.resolve("versions").resolve(mcVersion).resolve(mcVersion + ".json");
         if (Files.isRegularFile(json)) {
            try {
               JsonObject mappings = JsonParser.parseString(Files.readString(json)).getAsJsonObject().getAsJsonObject("downloads").getAsJsonObject("client_mappings");
               sha1 = mappings.get("sha1").getAsString();
               size = mappings.get("size").getAsLong();
               break;
            } catch (IOException | RuntimeException ignored) {
            }
         }
      }

      if (sha1 == null) {
         return null;
      }

      for (Path root : roots) {
         Path dir = root.resolve("libraries").resolve("net").resolve("minecraft").resolve("client");
         if (!Files.isDirectory(dir)) {
            continue;
         }

         try (java.util.stream.Stream<Path> files = Files.walk(dir, 2)) {
            for (Path candidate : files.filter(f -> {
               String name = f.getFileName().toString();
               return name.startsWith("client-" + mcVersion) && name.endsWith("-mappings.txt");
            }).toList()) {
               if (Files.size(candidate) == size && sha1.equalsIgnoreCase(sha1(candidate))) {
                  return candidate;
               }
            }
         } catch (IOException ignored) {
         }
      }

      return null;
   }

   /** A pasta do jogo e as pastas habituais do launcher oficial (Windows, Linux, macOS). */
   private static java.util.List<Path> launcherRoots() {
      java.util.List<Path> roots = new java.util.ArrayList<>();
      roots.add(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir());
      String appData = System.getenv("APPDATA");
      if (appData != null) {
         roots.add(Path.of(appData, ".minecraft"));
      }

      String home = System.getProperty("user.home");
      roots.add(Path.of(home, ".minecraft"));
      roots.add(Path.of(home, "Library", "Application Support", "minecraft"));
      return roots.stream().map(p -> p.toAbsolutePath().normalize()).distinct().filter(Files::isDirectory).toList();
   }

   private static String sha1(Path file) throws IOException {
      try (InputStream in = Files.newInputStream(file)) {
         java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-1");
         byte[] buffer = new byte[65536];
         for (int n = in.read(buffer); n > 0; n = in.read(buffer)) {
            digest.update(buffer, 0, n);
         }

         return java.util.HexFormat.of().formatHex(digest.digest());
      } catch (java.security.NoSuchAlgorithmException e) {
         throw new IOException(e);
      }
   }

   private static void download(String mcVersion, Path target) throws IOException {
      NeoBridge.LOG.info("Baixando mapeamentos Mojang para {} (so na primeira vez)...", mcVersion);
      HttpClient http = HttpClient.newBuilder().followRedirects(Redirect.NORMAL).build();
      JsonObject manifest = getJson(http, "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
      String versionUrl = null;

      for (JsonElement v : manifest.getAsJsonArray("versions")) {
         if (mcVersion.equals(v.getAsJsonObject().get("id").getAsString())) {
            versionUrl = v.getAsJsonObject().get("url").getAsString();
            break;
         }
      }

      if (versionUrl == null) {
         throw new IOException("Versao " + mcVersion + " nao encontrada no manifesto da Mojang");
      } else {
         JsonObject clientMappings = getJson(http, versionUrl).getAsJsonObject("downloads").getAsJsonObject("client_mappings");
         String mappingsUrl = clientMappings.get("url").getAsString();
         Files.createDirectories(target.getParent());
         Path tmp = target.resolveSibling(target.getFileName() + ".tmp");

         try (InputStream in = send(http, mappingsUrl)) {
            Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
         }

         // download cortado ou corrompido nao fica guardado como se fosse bom
         String expected = clientMappings.has("sha1") ? clientMappings.get("sha1").getAsString() : null;
         if (expected != null && !expected.equalsIgnoreCase(sha1(tmp))) {
            Files.deleteIfExists(tmp);
            throw new IOException("mapeamentos descarregados com SHA-1 diferente do oficial");
         }

         Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
      }
   }

   private static JsonObject getJson(HttpClient http, String url) throws IOException {
      JsonObject var3;
      try (InputStream in = send(http, url)) {
         var3 = JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
      }

      return var3;
   }

   private static InputStream send(HttpClient http, String url) throws IOException {
      try {
         HttpResponse<InputStream> res = http.send(HttpRequest.newBuilder(URI.create(url)).GET().build(), BodyHandlers.ofInputStream());
         if (res.statusCode() != 200) {
            throw new IOException("HTTP " + res.statusCode() + " em " + url);
         } else {
            return res.body();
         }
      } catch (InterruptedException var3) {
         Thread.currentThread().interrupt();
         throw new IOException(var3);
      }
   }
}
