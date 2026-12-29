/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.function.BiPredicate;
import java.util.function.Supplier;

public interface IExtensionPoint {
   /**
    * Como o Forge decide se um mod do outro lado serve. Aqui ninguem o consulta: a ligacao e do Fabric, que nao recusa
    * um servidor por lhe faltar um mod, mas quase todos os mods Forge so de cliente o registam ao arrancar.
    */
   record DisplayTest(Supplier<String> suppliedVersion, BiPredicate<String, Boolean> remoteVersionTest) implements IExtensionPoint {
      public static final String IGNORESERVERONLY = "OHNOES\uD83D\uDE31\uD83D\uDE31\uD83D\uDE31\uD83D\uDE31\uD83D\uDE31\uD83D\uDE31";
      public static final Supplier<DisplayTest> IGNORE_SERVER_VERSION = () -> new DisplayTest(IGNORESERVERONLY, (remote, isServer) -> true);
      public static final Supplier<DisplayTest> IGNORE_ALL_VERSION = () -> new DisplayTest("", (remote, isServer) -> true);

      public DisplayTest(String version, BiPredicate<String, Boolean> remoteVersionTest) {
         this(() -> version, remoteVersionTest);
      }
   }
}
