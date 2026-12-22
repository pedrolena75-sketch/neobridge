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

   void unregister(Object var1);

   <T extends Event> T post(T var1);

   <T extends Event> T post(EventPriority var1, T var2);

   void start();
}
