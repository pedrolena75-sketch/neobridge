/*
 * Copyright (c) neoforge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

/** Configuracao do proprio NeoForge: so os valores consultados por mods, com os valores padrao. */
public final class NeoForgeConfig {
   public static final NeoForgeConfig.Client CLIENT;
   public static final NeoForgeConfig.Common COMMON;
   public static final NeoForgeConfig.Server SERVER;
   static final ModConfigSpec CLIENT_SPEC;
   static final ModConfigSpec COMMON_SPEC;
   static final ModConfigSpec SERVER_SPEC;

   static {
      var client = new ModConfigSpec.Builder().configure(NeoForgeConfig.Client::new);
      CLIENT = client.getLeft();
      CLIENT_SPEC = client.getRight();
      var common = new ModConfigSpec.Builder().configure(NeoForgeConfig.Common::new);
      COMMON = common.getLeft();
      COMMON_SPEC = common.getRight();
      var server = new ModConfigSpec.Builder().configure(NeoForgeConfig.Server::new);
      SERVER = server.getLeft();
      SERVER_SPEC = server.getRight();
   }

   private NeoForgeConfig() {
   }

   public static class Client {
      public final ModConfigSpec.BooleanValue experimentalForgeLightPipelineEnabled;
      public final ModConfigSpec.BooleanValue showLoadWarnings;
      public final ModConfigSpec.BooleanValue useCombinedDepthStencilAttachment;

      Client(ModConfigSpec.Builder builder) {
         this.experimentalForgeLightPipelineEnabled = builder.define("experimentalForgeLightPipelineEnabled", false);
         this.showLoadWarnings = builder.define("showLoadWarnings", true);
         this.useCombinedDepthStencilAttachment = builder.define("useCombinedDepthStencilAttachment", false);
      }
   }

   public static class Common {
      public final ModConfigSpec.BooleanValue attributeAdvancedTooltipDebugInfo;

      Common(ModConfigSpec.Builder builder) {
         this.attributeAdvancedTooltipDebugInfo = builder.define("attributeAdvancedTooltipDebugInfo", true);
      }
   }

   public static class Server {
      public final ModConfigSpec.BooleanValue removeErroringBlockEntities;
      public final ModConfigSpec.BooleanValue removeErroringEntities;
      public final ModConfigSpec.ConfigValue<String> permissionHandler;

      Server(ModConfigSpec.Builder builder) {
         this.removeErroringBlockEntities = builder.define("removeErroringBlockEntities", false);
         this.removeErroringEntities = builder.define("removeErroringEntities", false);
         this.permissionHandler = builder.define("permissionHandler", "neoforge:default_handler");
      }
   }
}
