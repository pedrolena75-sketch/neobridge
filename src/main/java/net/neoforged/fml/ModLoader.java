package net.neoforged.fml;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public final class ModLoader {
   private ModLoader() {
   }

   /** Publica o evento no barramento de cada mod NeoForge carregado. */
   public static <T extends Event & IModBusEvent> void postEvent(T event) {
      for (ModContainer container : ModList.get().neobridge$containers()) {
         container.getEventBus().post(event);
      }
   }

   public static <T extends Event & IModBusEvent> T postEventWithReturn(T event) {
      postEvent(event);
      return event;
   }

   // Ponte: o FML recolhe aqui os problemas de carregamento. No NeoBridge quem carrega e o Fabric, por isso a
   // lista existe para a API e os ecras deles, e so se enche se alguem chamar o addLoadingIssue.
   private static final java.util.List<ModLoadingIssue> LOADING_ISSUES =
         java.util.Collections.synchronizedList(new java.util.ArrayList<>());

   public static void addLoadingIssue(ModLoadingIssue issue) {
      LOADING_ISSUES.add(issue);
   }

   public static java.util.List<ModLoadingIssue> getLoadingIssues() {
      return java.util.List.copyOf(LOADING_ISSUES);
   }

   public static boolean hasErrors() {
      return LOADING_ISSUES.stream().anyMatch(i -> i.severity() == ModLoadingIssue.Severity.ERROR);
   }
}
