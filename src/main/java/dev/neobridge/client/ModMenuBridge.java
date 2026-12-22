package dev.neobridge.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.loader.Toml;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * Os mods NeoForge na lista do Mod Menu (nome, versao, descricao, autores, logotipo, insignia "Forge") e o botao de
 * configurar dos que registam um IConfigScreenFactory. Os que ficaram de fora aparecem com o motivo. Tudo por
 * reflexao: sem o Mod Menu instalado nada muda, e uma versao do Mod Menu com outra estrutura so fica sem eles.
 */
public final class ModMenuBridge {
   private ModMenuBridge() {
   }

   public static void install() {
      if (FabricLoader.getInstance().isModLoaded("modmenu")) {
         // depois de todos os ClientModInitializer: o Mod Menu ja montou a sua lista
         ClientLifecycleEvents.CLIENT_STARTED.register(client -> addMods());
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void addMods() {
      try {
         Class<?> modMenu = Class.forName("com.terraformersmc.modmenu.ModMenu");
         Class<?> modType = Class.forName("com.terraformersmc.modmenu.util.mod.Mod");
         Class<? extends Enum> badgeType = (Class<? extends Enum>)Class.forName("com.terraformersmc.modmenu.util.mod.Mod$Badge");
         Class<?> factoryType = Class.forName("com.terraformersmc.modmenu.api.ConfigScreenFactory");
         Map<String, Object> mods = (Map<String, Object>)modMenu.getField("MODS").get(null);
         Map<String, Object> roots = (Map<String, Object>)modMenu.getField("ROOT_MODS").get(null);
         Field factoriesField = modMenu.getDeclaredField("configScreenFactories");
         factoriesField.setAccessible(true);
         Map<String, Object> factories = (Map<String, Object>)factoriesField.get(null);
         Set<Object> badges = Set.of(Enum.valueOf(badgeType, "PATCHWORK_FORGE"));
         int added = 0;
         for (NeoModManager.ModView view : NeoModManager.views()) {
            String id = view.status().modId();
            // a versao Fabric do mesmo mod (ou um mod Fabric com o mesmo id) ja esta na lista
            if (mods.containsKey(id)) {
               continue;
            }

            Info info = Info.of(view);
            Object mod = Proxy.newProxyInstance(modType.getClassLoader(), new Class<?>[]{modType}, info);
            mods.put(id, mod);
            roots.put(id, mod);
            info.badges = badges;
            added++;
            if (view.container() != null && !view.status().failed()) {
               view.container().getCustomExtension(IConfigScreenFactory.class).ifPresent(factory -> factories.put(id, configFactory(factoryType, view, factory)));
            }
         }

         modMenu.getMethod("clearModCountCache").invoke(null);
         NeoBridge.LOG.info("Mod Menu: {} mod(s) NeoForge na lista", added);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
         NeoBridge.LOG.warn("Mod Menu: os mods NeoForge nao foram juntados a lista ({})", e.toString());
      }
   }

   private static Object configFactory(Class<?> factoryType, NeoModManager.ModView view, IConfigScreenFactory factory) {
      return Proxy.newProxyInstance(factoryType.getClassLoader(), new Class<?>[]{factoryType}, (proxy, method, args) -> {
         switch (method.getName()) {
            case "create":
               try {
                  return factory.createScreen(view.container(), (Screen)args[0]);
               } catch (RuntimeException | LinkageError e) {
                  NeoBridge.LOG.warn("Ecra de configuracao de {} falhou", view.status().modId(), e);
                  return null;
               }
            case "equals":
               return proxy == args[0];
            case "hashCode":
               return System.identityHashCode(proxy);
            default:
               return "ConfigScreenFactory[" + view.status().modId() + "]";
         }
      });
   }

   /** Um mod NeoForge visto pela interface Mod do Mod Menu. */
   private static final class Info implements InvocationHandler {
      final String id;
      final String name;
      final String version;
      final String description;
      final List<String> authors;
      final String website;
      final String issues;
      final Set<String> license;
      final Path logo;
      Set<Object> badges = Set.of();

      private Info(String id, String name, String version, String description, List<String> authors, String website, String issues, Set<String> license, Path logo) {
         this.id = id;
         this.name = name;
         this.version = version;
         this.description = description;
         this.authors = authors;
         this.website = website;
         this.issues = issues;
         this.license = license;
         this.logo = logo;
      }

      static Info of(NeoModManager.ModView view) {
         NeoModManager.ModStatus status = view.status();
         String description = view.description() == null ? "" : view.description();
         if (status.failed()) {
            description = "Desativado pelo NeoBridge: " + status.problem() + (description.isEmpty() ? "" : "\n\n" + description);
         }

         List<String> authors = List.of();
         String website = null;
         String issues = null;
         Set<String> license = Set.of();
         Path logo = null;
         if (view.jar() != null) {
            try {
               Path root = view.jar().root();
               Map<String, Object> toml = Toml.parse(Files.readString(root.resolve("META-INF/neoforge.mods.toml"), StandardCharsets.UTF_8));
               issues = string(toml.get("issueTrackerURL"));
               String lic = string(toml.get("license"));
               license = lic == null ? Set.of() : Set.of(lic);
               String logoFile = string(toml.get("logoFile"));
               for (Map<String, Object> mod : Toml.tables(toml, "mods")) {
                  if (status.modId().equals(mod.get("modId"))) {
                     String a = string(mod.get("authors"));
                     authors = a == null ? List.of() : List.of(a);
                     website = string(mod.get("displayURL"));
                     logoFile = mod.get("logoFile") != null ? string(mod.get("logoFile")) : logoFile;
                  }
               }

               if (logoFile != null && Files.isRegularFile(root.resolve(logoFile))) {
                  logo = root.resolve(logoFile);
               }
            } catch (Exception ignored) {
               // sem metadados extra: fica com nome, versao e descricao
            }
         }

         return new Info(status.modId(), status.displayName(), status.version(), description, authors, website, issues, license, logo);
      }

      private static String string(Object value) {
         return value == null || value.toString().isBlank() ? null : value.toString().trim();
      }

      private Object icon() {
         if (this.logo == null) {
            return null;
         }

         try (InputStream in = Files.newInputStream(this.logo)) {
            return new DynamicTexture(NativeImage.read(in));
         } catch (Exception e) {
            return null;
         }
      }

      @Override
      public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
         return switch (method.getName()) {
            case "getId" -> this.id;
            case "getName", "getTranslatedName" -> this.name;
            case "getDescription" -> this.description;
            case "getVersion" -> this.version;
            case "getPrefixedVersion" -> !this.version.isEmpty() && Character.isDigit(this.version.charAt(0)) ? "v" + this.version : this.version;
            case "getIcon" -> this.icon();
            case "getAuthors" -> this.authors;
            case "getContributors", "getLinks" -> Map.of();
            case "getCredits" -> new TreeMap<>();
            case "getBadges" -> this.badges;
            case "getWebsite" -> this.website;
            case "getIssueTracker" -> this.issues;
            case "getLicense" -> this.license;
            case "getSource", "getParent", "getUpdateChecker", "getUpdateInfo", "getSha512Hash" -> null;
            case "isReal" -> true;
            case "allowsUpdateChecks", "getChildHasUpdate", "isHidden", "hasUpdate" -> false;
            case "setUpdateChecker", "setUpdateInfo", "setChildHasUpdate" -> null;
            case "equals" -> proxy == args[0];
            case "hashCode" -> this.id.hashCode();
            case "toString" -> "NeoForge mod " + this.id;
            default -> method.isDefault() ? InvocationHandler.invokeDefault(proxy, method, args) : defaultValue(method.getReturnType());
         };
      }

      private static Object defaultValue(Class<?> type) {
         if (type == boolean.class) {
            return false;
         } else if (type == int.class) {
            return 0;
         } else if (type == List.class) {
            return new ArrayList<>();
         } else if (type == Set.class) {
            return Set.of();
         } else if (type == Map.class) {
            return Map.of();
         }

         return null;
      }
   }
}
