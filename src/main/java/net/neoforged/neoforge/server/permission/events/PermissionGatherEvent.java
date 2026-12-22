package net.neoforged.neoforge.server.permission.events;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;

public abstract class PermissionGatherEvent extends Event {
   public static class Nodes extends PermissionGatherEvent {
      private final Set<PermissionNode<?>> nodes = new LinkedHashSet<>();

      public Collection<PermissionNode<?>> getNodes() {
         return Collections.unmodifiableCollection(this.nodes);
      }

      public void addNodes(PermissionNode<?>... nodes) {
         Collections.addAll(this.nodes, nodes);
      }

      public void addNodes(Iterable<PermissionNode<?>> nodes) {
         nodes.forEach(this.nodes::add);
      }
   }
}
