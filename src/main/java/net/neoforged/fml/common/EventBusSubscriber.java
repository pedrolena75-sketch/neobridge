/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.neoforged.api.distmarker.Dist;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface EventBusSubscriber {
   Dist[] value() default {Dist.CLIENT, Dist.DEDICATED_SERVER};

   String modid() default "";

   EventBusSubscriber.Bus bus() default EventBusSubscriber.Bus.GAME;

   public static enum Bus {
      GAME,
      MOD,
      /** o nome do Forge para o bus do jogo: @Mod.EventBusSubscriber(bus = Bus.FORGE) */
      FORGE;
   }
}
