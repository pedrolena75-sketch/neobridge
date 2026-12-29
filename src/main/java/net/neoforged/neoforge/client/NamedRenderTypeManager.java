package net.neoforged.neoforge.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** As camadas que um "render_type" do JSON pode pedir: as do vanilla e as que os mods registarem. */
public final class NamedRenderTypeManager {
   public static final Map<ResourceLocation, RenderTypeGroup> NEOBRIDGE$NAMED = new HashMap<>();

   private NamedRenderTypeManager() {
   }

   public static RenderTypeGroup get(ResourceLocation name) {
      return RenderTypeGroup.named(name);
   }

   public static void init() {
   }
}
