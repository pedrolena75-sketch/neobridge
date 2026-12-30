package dev.neobridge;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;

public final class NeoBridgeServer implements DedicatedServerModInitializer {
   public void onInitializeServer() {
      if (NeoModManager.hasMods()) {
         NeoModManager.postToAll(FMLDedicatedServerSetupEvent::new, "server setup");
         NeoModManager.postToAll(FMLLoadCompleteEvent::new, "load complete");
         NeoModManager.registerPayloads();
      }
   }
}
