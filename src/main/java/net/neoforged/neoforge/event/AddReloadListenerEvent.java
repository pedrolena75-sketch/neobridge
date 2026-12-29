package net.neoforged.neoforge.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.Event;

public class AddReloadListenerEvent extends Event {
   private final List<PreparableReloadListener> listeners = new ArrayList<>();
   private final ReloadableServerResources serverResources;
   private final RegistryAccess registryAccess;

   public AddReloadListenerEvent(ReloadableServerResources serverResources, RegistryAccess registryAccess) {
      this.serverResources = serverResources;
      this.registryAccess = registryAccess;
   }

   public void addListener(PreparableReloadListener listener) {
      this.listeners.add(listener);
   }

   public List<PreparableReloadListener> getListeners() {
      return Collections.unmodifiableList(this.listeners);
   }

   public ReloadableServerResources getServerResources() {
      return this.serverResources;
   }

   public net.neoforged.neoforge.common.conditions.ICondition.IContext getConditionContext() {
      return dev.neobridge.bridge.GameEventBridge.conditionContext();
   }

   public RegistryAccess getRegistryAccess() {
      return this.registryAccess;
   }
}
