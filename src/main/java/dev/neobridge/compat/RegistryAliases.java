package dev.neobridge.compat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;

/**
 * Os ids antigos que um mod mandou passar a apontar para ids novos (o addAlias do Forge e do NeoForge). Um mod que
 * mude o id de um bloco ou de um item declara aqui o nome antigo, para os mundos ja gravados nao perderem o que la
 * esta. O NeoBridge aceitava a chamada sem fazer nada, e o jogador ficava sem tudo o que tivesse o id antigo.
 */
public final class RegistryAliases {
   /** Por registo (minecraft:block e companhia): id antigo -> id novo. */
   private static final Map<ResourceLocation, Map<ResourceLocation, ResourceLocation>> ALIASES = new ConcurrentHashMap<>();

   private RegistryAliases() {
   }

   public static void add(ResourceLocation registry, ResourceLocation from, ResourceLocation to) {
      if (registry == null || from == null || to == null || from.equals(to)) {
         return;
      }

      ALIASES.computeIfAbsent(registry, k -> new ConcurrentHashMap<>()).put(from, to);
   }

   /** Para o caso normal, em que nao ha alias nenhum, sair de imediato: isto e consultado em cada procura do registo. */
   public static boolean none() {
      return ALIASES.isEmpty();
   }

   public static ResourceLocation resolve(ResourceLocation registry, ResourceLocation from) {
      Map<ResourceLocation, ResourceLocation> aliases = ALIASES.get(registry);
      if (aliases == null) {
         return null;
      }

      ResourceLocation to = aliases.get(from);
      // um alias que aponte para outro alias fica por seguir de proposito: um mod com um ciclo rebentava a pilha
      return to == null || aliases.containsKey(to) ? null : to;
   }
}
