package dev.neobridge.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.capability.FabricExports;
import dev.neobridge.runtime.LateLink;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

/**
 * /neobridge: o que o NeoBridge esta a fazer neste mundo, sem abrir o log. Sem argumentos da o resumo; "mods" mostra
 * cada mod NeoForge e porque falhou; "tempo-real [mod]" lista os membros que nao existem neste ambiente e ja foram
 * usados, com o valor seguro que receberam.
 */
public final class NeoBridgeCommand {
   /** No chat a lista corta aqui; a consola mostra tudo. */
   private static final int CHAT_LINES = 12;

   private NeoBridgeCommand() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         Commands.literal("neobridge")
            // so leitura: no mundo local qualquer jogador; num servidor dedicado so operadores
            .requires(source -> source.hasPermission(2) || !source.getServer().isDedicatedServer())
            .executes(NeoBridgeCommand::summary)
            .then(Commands.literal("mods").executes(NeoBridgeCommand::mods))
            .then(
               Commands.literal("tempo-real")
                  .executes(c -> realTime(c, null))
                  .then(
                     Commands.argument("mod", StringArgumentType.word())
                        .suggests((c, builder) -> SharedSuggestionProvider.suggest(NeoModManager.status().stream().map(NeoModManager.ModStatus::modId), builder))
                        .executes(c -> realTime(c, StringArgumentType.getString(c, "mod")))
                  )
            )
      );
   }

   private static int summary(CommandContext<CommandSourceStack> c) {
      List<NeoModManager.ModStatus> mods = NeoModManager.status();
      long failed = mods.stream().filter(NeoModManager.ModStatus::failed).count();
      String version = FabricLoader.getInstance().getModContainer(NeoBridge.MOD_ID).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("?");
      MutableComponent head = Component.literal("NeoBridge " + version).withStyle(ChatFormatting.GOLD)
         .append(Component.literal(" - " + mods.size() + " mod(s) NeoForge: ").withStyle(ChatFormatting.WHITE))
         .append(Component.literal((mods.size() - failed) + " a funcionar").withStyle(ChatFormatting.GREEN));
      if (failed > 0) {
         head.append(Component.literal(", " + failed + " desativado(s)").withStyle(ChatFormatting.RED));
      }

      send(c, head);
      int[] links = LateLink.stats();
      int missing = LateLink.fallbacks().size();
      send(c, line("Tempo real", links[0] + " ligacao(oes) ao que existe (jogo, Fabric API, outros mods), " + links[1] + " com valor seguro"
         + (missing > 0 ? "; " + missing + " membro(s) em falta ja usado(s)" : "")));
      int[] exports = FabricExports.counts();
      send(c, line("Transfer API do Fabric", exports[0] + " bloco(s) com inventario, " + exports[1] + " com tanque, " + exports[2] + " item(ns) com fluido"
         + (exports[3] > 0 ? ", " + exports[3] + " bloco(s) com energia (Team Reborn Energy)" : "")));
      send(c, Component.literal("Detalhes: /neobridge mods  |  /neobridge tempo-real [mod]").withStyle(ChatFormatting.GRAY));
      return mods.size();
   }

   private static int mods(CommandContext<CommandSourceStack> c) {
      List<NeoModManager.ModStatus> mods = NeoModManager.status();
      if (mods.isEmpty()) {
         send(c, Component.literal("Nenhum mod NeoForge (nem na pasta mods, nem em " + NeoBridge.MODS_FOLDER + ")").withStyle(ChatFormatting.GRAY));
         return 0;
      }

      Map<String, Integer> missingByMod = new HashMap<>();
      for (LateLink.Fallback f : LateLink.fallbacks()) {
         missingByMod.merge(String.valueOf(NeoModManager.modIdOf(f.caller())), 1, Integer::sum);
      }

      send(c, Component.literal("Mods NeoForge (" + mods.size() + "):").withStyle(ChatFormatting.GOLD));
      for (NeoModManager.ModStatus m : mods) {
         MutableComponent row;
         String note;
         if (m.failed()) {
            row = Component.literal("[desativado] ").withStyle(ChatFormatting.RED);
            note = Objects.requireNonNullElse(m.problem(), "falhou ao arrancar (ver logs/latest.log)");
         } else if (!m.missingDeps().isEmpty()) {
            row = Component.literal("[aviso] ").withStyle(ChatFormatting.YELLOW);
            note = "declara " + String.join(", ", m.missingDeps()) + " como obrigatorio (nao instalado); arrancou na mesma";
         } else {
            row = Component.literal("[ok] ").withStyle(ChatFormatting.GREEN);
            note = null;
         }

         int missing = missingByMod.getOrDefault(m.modId(), 0);
         if (missing > 0 && !m.failed()) {
            note = (note == null ? "" : note + "; ") + missing + " membro(s) em falta com valor seguro";
         }

         row.append(Component.literal(m.modId() + " " + m.version()).withStyle(ChatFormatting.WHITE));
         if (note != null) {
            row.append(Component.literal(" - " + shorten(note, 220)).withStyle(ChatFormatting.GRAY));
         }

         send(c, row);
      }

      return mods.size();
   }

   private static int realTime(CommandContext<CommandSourceStack> c, String mod) {
      int[] links = LateLink.stats();
      send(c, line("Tempo real", links[0] + " ligacao(oes) ao que existe, " + links[1] + " com valor seguro"));
      List<Row> rows = LateLink.fallbacks()
         .stream()
         .map(f -> new Row(Objects.requireNonNullElse(NeoModManager.modIdOf(f.caller()), "?"), f))
         .filter(r -> mod == null || r.mod().equals(mod))
         .sorted(Comparator.comparing(Row::mod).thenComparing(r -> r.fallback().member()))
         .toList();
      if (rows.isEmpty()) {
         send(c, Component.literal(mod == null ? "Nenhum membro em falta foi usado ate agora." : mod + " ainda nao usou nenhum membro em falta.")
            .withStyle(ChatFormatting.GREEN));
         return 0;
      }

      boolean console = !c.getSource().isPlayer();
      int shown = console ? rows.size() : Math.min(CHAT_LINES, rows.size());
      send(c, Component.literal("Membros em falta ja usados (" + rows.size() + ") e o que o NeoBridge fez:").withStyle(ChatFormatting.GOLD));
      for (int i = 0; i < shown; i++) {
         Row r = rows.get(i);
         String member = r.fallback().member();
         MutableComponent name = Component.literal(console ? member : simpleName(member)).withStyle(ChatFormatting.WHITE);
         if (!console) {
            name.withStyle(s -> s.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(member))));
         }

         send(c, Component.literal(r.mod() + ": ").withStyle(ChatFormatting.AQUA).append(name).append(Component.literal(" - " + r.fallback().detail()).withStyle(ChatFormatting.GRAY)));
      }

      if (shown < rows.size()) {
         send(c, Component.literal("... e mais " + (rows.size() - shown) + "; filtra com /neobridge tempo-real <mod> ou ve logs/latest.log").withStyle(ChatFormatting.GRAY));
      }

      if (LateLink.silenced()) {
         send(c, Component.literal("(houve mais membros em falta do que o registo guarda; os ultimos nao aparecem aqui)").withStyle(ChatFormatting.GRAY));
      }

      return rows.size();
   }

   private record Row(String mod, LateLink.Fallback fallback) {
   }

   private static MutableComponent line(String label, String text) {
      return Component.literal(label + ": ").withStyle(ChatFormatting.YELLOW).append(Component.literal(text).withStyle(ChatFormatting.WHITE));
   }

   private static void send(CommandContext<CommandSourceStack> c, Component text) {
      c.getSource().sendSuccess(() -> text, false);
   }

   /** "pacote.Classe.membro" -> "Classe.membro"; o nome completo fica no hover. */
   private static String simpleName(String member) {
      int dot = member.lastIndexOf('.');
      int start = dot > 0 ? member.lastIndexOf('.', dot - 1) : -1;
      return member.substring(start + 1);
   }

   private static String shorten(String s, int max) {
      return s.length() <= max ? s : s.substring(0, max - 3) + "...";
   }
}
