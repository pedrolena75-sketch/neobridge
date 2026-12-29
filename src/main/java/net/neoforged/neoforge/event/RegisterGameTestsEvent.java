/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event;

import java.util.Set;
import java.lang.reflect.Method;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

// Testes de jogo (GameTest) dos mods NeoForge nao sao registados pelo NeoBridge.
public class RegisterGameTestsEvent extends Event implements IModBusEvent {
   public void register(Method testMethod) {
   }

   public void register(Class<?> testClass) {
   }
}
