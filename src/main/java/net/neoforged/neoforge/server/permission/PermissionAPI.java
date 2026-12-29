/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server.permission;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;

/** Sem handler de permissoes externo: sempre usa o resolver padrao de cada no (como o handler default do NeoForge). */
public final class PermissionAPI {
   private static volatile List<PermissionNode<?>> nodes = List.of();

   private PermissionAPI() {
   }

   public static Collection<PermissionNode<?>> getRegisteredNodes() {
      return nodes;
   }

   public static <T> T getPermission(ServerPlayer player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
      return node.getDefaultResolver().resolve(player, player.getUUID(), context);
   }

   public static <T> T getOfflinePermission(UUID player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
      return node.getDefaultResolver().resolve(null, player, context);
   }

   public static void initializePermissionAPI() {
      nodes = List.copyOf(NeoForge.EVENT_BUS.post(new PermissionGatherEvent.Nodes()).getNodes());
   }
}
