package dev.neobridge.compat;

import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;

/**
 * Chamadas do Forge que existem no NeoForge com o mesmo nome e outro tipo de resposta: em Java nao cabem na mesma
 * classe, por isso o ForgeJars aponta-as para aqui quando traduz o mod.
 */
public final class ForgeCalls {
   private ForgeCalls() {
   }

   /** No Forge o post responde se o evento foi cancelado; no NeoForge devolve o evento. */
   public static boolean post(IEventBus bus, Event event) {
      return bus.post(event).isCanceled();
   }

   public static Event.Result getResult(Event event) {
      return event.neobridge$result;
   }

   public static void setResult(Event event, Event.Result result) {
      event.neobridge$result = result;
   }
}
