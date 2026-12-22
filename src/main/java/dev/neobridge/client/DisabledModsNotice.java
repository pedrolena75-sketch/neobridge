package dev.neobridge.client;

import dev.neobridge.NeoModManager;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Ao entrar num mundo (uma vez por arranque), os mods NeoForge que o NeoBridge desativou e porque. Os blocos e itens
 * deles continuam no jogo, mas sem modelos (roxos e pretos) e sem funcionar; antes so o log e o Mod Menu o diziam.
 */
final class DisabledModsNotice {
   private static final int MAX_LINES = 5;
   private static boolean shown;

   private DisabledModsNotice() {
   }

   static void install() {
      ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> mc.execute(() -> show(mc)));
   }

   private static void show(Minecraft mc) {
      List<NeoModManager.ModStatus> disabled = NeoModManager.disabled();
      if (shown || mc.player == null || disabled.isEmpty()) {
         return;
      }

      shown = true;
      String head = disabled.size() == 1 ? "1 mod NeoForge esta desativado:" : disabled.size() + " mods NeoForge estao desativados:";
      mc.player.displayClientMessage(
         Component.literal("[NeoBridge] ").withStyle(ChatFormatting.GOLD).append(Component.literal(head).withStyle(ChatFormatting.YELLOW)), false
      );
      for (NeoModManager.ModStatus m : disabled.subList(0, Math.min(MAX_LINES, disabled.size()))) {
         String problem = Objects.requireNonNullElse(m.problem(), "falhou ao arrancar (ver logs/latest.log)");
         mc.player.displayClientMessage(
            Component.literal(" - " + m.displayName() + ": ").withStyle(ChatFormatting.YELLOW).append(Component.literal(problem).withStyle(ChatFormatting.GRAY)), false
         );
      }

      String more = disabled.size() > MAX_LINES ? " (e mais " + (disabled.size() - MAX_LINES) + ")" : "";
      mc.player.displayClientMessage(
         Component.literal("Os blocos e itens deles nao funcionam" + more + ". Detalhes: /neobridge mods").withStyle(ChatFormatting.GRAY), false
      );
   }
}
