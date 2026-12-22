package dev.neobridge.event;

import java.util.function.Consumer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;

public final class TypedListeners {
   private TypedListeners() {
   }

   public static void addListener(IEventBus bus, Consumer consumer, Class type) {
      bus.addListener(type, consumer);
   }

   public static void addListener(IEventBus bus, EventPriority priority, Consumer consumer, Class type) {
      bus.addListener(priority, type, consumer);
   }

   public static void addListener(IEventBus bus, EventPriority priority, boolean receiveCanceled, Consumer consumer, Class type) {
      bus.addListener(priority, receiveCanceled, type, consumer);
   }

   public static void addListener(IEventBus bus, boolean receiveCanceled, Consumer consumer, Class type) {
      bus.addListener(receiveCanceled, type, consumer);
   }
}
