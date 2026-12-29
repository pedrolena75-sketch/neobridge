package dev.neobridge.client;

import com.mojang.datafixers.util.Either;
import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/** As linhas de um tooltip: os mods podem mudar a lista, e o texto que sairia do ecra dos dois lados e partido. */
public final class TooltipGather {
   private static final int MARGIN = 16;

   private TooltipGather() {
   }

   /** null se ninguem mexe na lista e tudo cabe: fica o tooltip do vanilla, com o que outros mods la puseram. */
   public static List<ClientTooltipComponent> gather(
      ItemStack stack, List<? extends FormattedText> text, Optional<TooltipComponent> image, int mouseX, int screenWidth, int screenHeight, Font font
   ) {
      boolean listened = ((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(RenderTooltipEvent.GatherComponents.class);
      if (!listened && fits(text, mouseX, screenWidth, font)) {
         return null;
      }

      List<Either<FormattedText, TooltipComponent>> elements = new ArrayList<>(text.size() + 1);
      text.forEach(line -> elements.add(Either.left(line)));
      image.ifPresent(i -> elements.add(Math.min(1, elements.size()), Either.right(i)));
      int maxWidth = -1;
      if (listened) {
         RenderTooltipEvent.GatherComponents event = NeoForge.EVENT_BUS
            .post(new RenderTooltipEvent.GatherComponents(stack, screenWidth, screenHeight, elements, -1));
         if (event.isCanceled()) {
            return List.of();
         }

         maxWidth = event.getMaxWidth();
      }

      List<FormattedText> lines = elements.stream().flatMap(e -> e.left().stream()).toList();
      int room = Math.max(1, Math.max(mouseX - MARGIN, screenWidth - mouseX - MARGIN));
      int limit = fits(lines, mouseX, screenWidth, font) ? maxWidth : maxWidth > 0 ? Math.min(maxWidth, room) : room;
      return new ArrayList<>(elements.stream()
         .flatMap(e -> e.map(line -> split(line, limit, font), i -> Stream.of(ClientTooltipComponent.create(i))))
         .toList());
   }

   private static boolean fits(List<? extends FormattedText> lines, int mouseX, int screenWidth, Font font) {
      int width = 0;
      for (int i = 0; i < lines.size(); i++) {
         width = Math.max(width, font.width(lines.get(i)));
      }

      return width <= Math.max(mouseX - MARGIN, screenWidth - mouseX - MARGIN);
   }

   private static Stream<ClientTooltipComponent> split(FormattedText line, int limit, Font font) {
      return limit > 0 && font.width(line) > limit
         ? font.getSplitter().splitLines(line, limit, Style.EMPTY).stream().map(TooltipGather::component)
         : Stream.of(component(line));
   }

   private static ClientTooltipComponent component(FormattedText line) {
      return ClientTooltipComponent.create(Language.getInstance().getVisualOrder(line));
   }
}
