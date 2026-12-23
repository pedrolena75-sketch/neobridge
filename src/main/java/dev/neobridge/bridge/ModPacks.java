package dev.neobridge.bridge;

import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.RepositorySource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** Pergunta aos mods que packs querem juntar ao jogo. E assim que um mod NeoForge poe um resource pack ou um data
 * pack dentro do proprio jar (texturas alternativas, receitas de compatibilidade). O evento estava todo escrito mas
 * nunca era postado: esses packs simplesmente nao existiam para o jogador.
 *
 * Como no NeoForge, pergunta-se a cada repositorio de packs que o jogo cria, e nao uma vez so: assim nao se corre o
 * risco de perguntar antes de os mods existirem e ficar com a resposta vazia para sempre. */
public final class ModPacks {
   private ModPacks() {
   }

   public static List<RepositorySource> sources(PackType type) {
      List<RepositorySource> found = new ArrayList<>();

      try {
         NeoModManager.postToAll(container -> new AddPackFindersEvent(type, found::add), "packs de " + type);
      } catch (Throwable t) {
         NeoBridge.LOG.error("Falha a perguntar aos mods que packs querem juntar", t);
         return List.of();
      }

      if (!found.isEmpty()) {
         NeoBridge.LOG.info("Os mods juntaram {} fonte(s) de packs de {}", found.size(), type);
      }

      return found;
   }
}
