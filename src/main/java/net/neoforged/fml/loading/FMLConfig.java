/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading;

public final class FMLConfig {
   private FMLConfig() {
   }

   public static boolean getBoolConfigValue(FMLConfig.ConfigValue value) {
      return value.defaultValue instanceof Boolean b && b;
   }

   public static int getIntConfigValue(FMLConfig.ConfigValue value) {
      return value.defaultValue instanceof Integer i ? i : 0;
   }

   public static String getConfigValue(FMLConfig.ConfigValue value) {
      return String.valueOf(value.defaultValue);
   }

   @SuppressWarnings("unchecked")
   public static <A> java.util.List<A> getListConfigValue(FMLConfig.ConfigValue value) {
      return value.defaultValue instanceof java.util.List<?> list ? (java.util.List<A>)list : java.util.List.of();
   }

   public static <T> void updateConfig(FMLConfig.ConfigValue value, T newValue) {
      // sem fml.toml: as opcoes ficam nos valores por omissao
   }

   /** Pasta das configs por omissao, relativa a pasta do jogo (o Pipez copia de la as configs de servidor). */
   public static String defaultConfigPath() {
      return getConfigValue(FMLConfig.ConfigValue.DEFAULT_CONFIG_PATH);
   }

   public enum ConfigValue {
      EARLY_WINDOW_CONTROL(false),
      MAX_THREADS(-1),
      VERSION_CHECK(false),
      DEFAULT_CONFIG_PATH("defaultconfigs"),
      DISABLE_OPTIMIZED_DFU(true),
      EARLY_WINDOW_PROVIDER("none"),
      EARLY_WINDOW_WIDTH(854),
      EARLY_WINDOW_HEIGHT(480),
      EARLY_WINDOW_FBSCALE(1),
      EARLY_WINDOW_MAXIMIZED(false),
      EARLY_WINDOW_SKIP_GL_VERSIONS(""),
      EARLY_WINDOW_SQUIR(false);

      private final Object defaultValue;

      ConfigValue(Object defaultValue) {
         this.defaultValue = defaultValue;
      }
   }
}
