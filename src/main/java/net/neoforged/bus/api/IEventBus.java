/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

import java.util.function.Consumer;

public interface IEventBus {
   void register(Object var1);

   <T extends Event> void addListener(Consumer<T> var1);

   <T extends Event> void addListener(Class<T> var1, Consumer<T> var2);

   <T extends Event> void addListener(EventPriority var1, Consumer<T> var2);

   <T extends Event> void addListener(EventPriority var1, Class<T> var2, Consumer<T> var3);

   <T extends Event> void addListener(EventPriority var1, boolean var2, Consumer<T> var3);

   <T extends Event> void addListener(EventPriority var1, boolean var2, Class<T> var3, Consumer<T> var4);

   <T extends Event> void addListener(boolean var1, Consumer<T> var2);

   <T extends Event> void addListener(boolean var1, Class<T> var2, Consumer<T> var3);

   /**
    * O addGenericListener do Forge, que o NeoForge ja nao tem. E assim que um mod Forge pendura capabilities sem ser
    * por @SubscribeEvent: EVENT_BUS.addGenericListener(Entity.class, this::aoPendurar). Sem isto a chamada nao
    * encontrava metodo nenhum, o listener nunca era registado, e as capabilities desse mod nunca chegavam a existir.
    */
   default <T extends Event> void addGenericListener(Class<?> genericClassFilter, Consumer<T> consumer) {
      this.addListener(onlyFor(genericClassFilter, consumer));
   }

   default <T extends Event> void addGenericListener(Class<?> genericClassFilter, EventPriority priority, Consumer<T> consumer) {
      this.addListener(priority, onlyFor(genericClassFilter, consumer));
   }

   default <T extends Event> void addGenericListener(Class<?> genericClassFilter, EventPriority priority, boolean receiveCanceled, Consumer<T> consumer) {
      this.addListener(priority, receiveCanceled, onlyFor(genericClassFilter, consumer));
   }

   default <T extends Event> void addGenericListener(
      Class<?> genericClassFilter, EventPriority priority, boolean receiveCanceled, Class<T> eventType, Consumer<T> consumer
   ) {
      this.addListener(priority, receiveCanceled, eventType, onlyFor(genericClassFilter, consumer));
   }

   /**
    * O Forge compara o tipo generico do evento com o filtro por igualdade; aqui aceita-se tambem uma subclasse, que so
    * pode fazer o listener correr mais vezes, nunca menos.
    */
   private static <T extends Event> Consumer<T> onlyFor(Class<?> genericClassFilter, Consumer<T> consumer) {
      return event -> {
         if (!(event instanceof net.neoforged.neoforge.event.AttachCapabilitiesEvent<?> attach)
            || genericClassFilter == null
            || genericClassFilter.isAssignableFrom(attach.getType())) {
            consumer.accept(event);
         }
      };
   }

   void unregister(Object var1);

   <T extends Event> T post(T var1);

   <T extends Event> T post(EventPriority var1, T var2);

   void start();
}
