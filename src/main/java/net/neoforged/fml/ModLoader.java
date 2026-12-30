/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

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

   /** O mesmo evento a todos os mods, por ordem, cada um como mod ativo; quem rebentar fica desativado. */
   public static <T extends Event & IModBusEvent> void postEventWrapContainerInModOrder(T event) {
      String stage = event instanceof net.neoforged.neoforge.registries.RegisterEvent r
         ? "registrar " + r.getRegistryKey().location()
         : event.getClass().getSimpleName();
      dev.neobridge.NeoModManager.postToAll(c -> event, stage);
   }

   public static <T extends Event & IModBusEvent> void runEventGenerator(java.util.function.Function<ModContainer, T> generator) {
      dev.neobridge.NeoModManager.postToAll(generator::apply, "evento de mod");
   }

   public static java.util.List<ModLoadingIssue> getLoadingErrors() {
      return getLoadingIssues().stream().filter(i -> i.severity() == ModLoadingIssue.Severity.ERROR).toList();
   }

   public static java.util.List<ModLoadingIssue> getLoadingWarnings() {
      return getLoadingIssues().stream().filter(i -> i.severity() == ModLoadingIssue.Severity.WARNING).toList();
   }

   public static void clearLoadingIssues() {
      LOADING_ISSUES.clear();
   }

   public static <T extends Event & IModBusEvent> T postEventWithReturn(T event) {
      postEvent(event);
      return event;
   }

   // Ponte: o FML recolhe aqui os problemas de carregamento. No NeoBridge quem carrega e o Fabric, por isso a
   // lista existe para a API e os ecras deles, e so se enche se alguem chamar o addLoadingIssue.
   private static final java.util.List<ModLoadingIssue> LOADING_ISSUES =
         java.util.Collections.synchronizedList(new java.util.ArrayList<>());

   // ---- do Forge, onde o ModLoader e um objeto ----

   private static final ModLoader INSTANCE = new ModLoader();

   public static ModLoader get() {
      return INSTANCE;
   }

   public void addWarning(ModLoadingWarning warning) {
      addLoadingIssue(warning.neobridge$issue());
   }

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
