package dev.neobridge.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/**
 * No NeoForge os mods constroem-se com {@code Minecraft.options} ja criado; no Fabric os entrypoints correm antes, e um mod
 * que guarde ali as teclas de andar (o CameraController do SecurityCraft) partia-se para sempre. As opcoes criam-se mais
 * cedo, so se veem enquanto os mods NeoForge correm (a Fabric API recusa teclas novas quando ja ha opcoes) e o construtor
 * do Minecraft fica com esta mesma instancia, para as teclas guardadas serem as verdadeiras.
 */
public final class EarlyOptions {
   private static Options early;

   private EarlyOptions() {
   }

   public static void show() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options == null) {
         if (early == null) {
            early = new Options(minecraft, FabricLoader.getInstance().getGameDir().toFile());
         }

         minecraft.options = early;
      }
   }

   public static void hide() {
      Minecraft minecraft = Minecraft.getInstance();
      if (early != null && minecraft != null && minecraft.options == early) {
         minecraft.options = null;
      }
   }

   /** As que ja existem, lidas outra vez por causa das teclas que os mods Fabric entretanto juntaram; ou null. */
   public static Options take() {
      Options options = early;
      early = null;
      if (options != null) {
         options.load();
      }

      return options;
   }
}
