/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.javafmlmod;

import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.modscan.ModAnnotation;

/** O registo das classes anotadas e feito pelo NeoModManager; aqui fica so a leitura dos lados da anotacao, que os mods usam. */
public class AutomaticEventSubscriber {
   @SuppressWarnings("unchecked")
   public static EnumSet<Dist> getSides(Object data) {
      return data == null
         ? EnumSet.allOf(Dist.class)
         : ((List<ModAnnotation.EnumHolder>)data).stream().map(h -> Dist.valueOf(h.value())).collect(Collectors.toCollection(() -> EnumSet.noneOf(Dist.class)));
   }
}
