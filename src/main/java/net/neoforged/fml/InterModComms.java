/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

public final class InterModComms {
   private static final Map<String, List<InterModComms.IMCMessage>> CONTAINER_QUEUES = new ConcurrentHashMap<>();

   private InterModComms() {
   }

   public static boolean sendTo(String modId, String method, Supplier<?> thing) {
      if (!ModList.get().isLoaded(modId)) {
         return false;
      }

      String sender = ModLoadingContext.get().neobridge$active() == null ? "minecraft" : ModLoadingContext.get().neobridge$active().getModId();
      CONTAINER_QUEUES.computeIfAbsent(modId, k -> new ArrayList<>()).add(new InterModComms.IMCMessage(sender, modId, method, thing));
      return true;
   }

   public static boolean sendTo(String senderModId, String modId, String method, Supplier<?> thing) {
      if (!ModList.get().isLoaded(modId)) {
         return false;
      }

      CONTAINER_QUEUES.computeIfAbsent(modId, k -> new ArrayList<>()).add(new InterModComms.IMCMessage(senderModId, modId, method, thing));
      return true;
   }

   public static Stream<InterModComms.IMCMessage> getMessages(String modId, Predicate<String> methodMatcher) {
      List<InterModComms.IMCMessage> queue = CONTAINER_QUEUES.get(modId);
      if (queue == null) {
         return Stream.empty();
      }

      List<InterModComms.IMCMessage> out = new ArrayList<>();
      Iterator<InterModComms.IMCMessage> it = queue.iterator();

      while (it.hasNext()) {
         InterModComms.IMCMessage msg = it.next();
         if (methodMatcher.test(msg.method())) {
            out.add(msg);
            it.remove();
         }
      }

      return out.stream();
   }

   public static Stream<InterModComms.IMCMessage> getMessages(String modId) {
      return getMessages(modId, s -> true);
   }

   public record IMCMessage(String senderModId, String modId, String method, Supplier<?> messageSupplier) {
      public String getSenderModId() {
         return this.senderModId;
      }

      public String getModId() {
         return this.modId;
      }

      public String getMethod() {
         return this.method;
      }

      @SuppressWarnings("unchecked")
      public <T> Supplier<T> getMessageSupplier() {
         return (Supplier<T>)this.messageSupplier;
      }
   }
}
