package net.neoforged.neoforge.client;

import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** As camadas que um "render_type" do JSON pode pedir: as do vanilla e as que os mods registarem. */
public final class NamedRenderTypeManager {
   public static final Map<ResourceLocation, RenderTypeGroup> NEOBRIDGE$NAMED = new HashMap<>();

   /** Mods (o Fusion) trocam este mapa com um mixin no fim do init. */
   private static ImmutableMap<ResourceLocation, RenderTypeGroup> RENDER_TYPES = ImmutableMap.of();

   private NamedRenderTypeManager() {
   }

   public static RenderTypeGroup get(ResourceLocation name) {
      return RenderTypeGroup.named(name);
   }

   /** Depois do evento: corre o init, com o que os mixins la puserem, e junta o resultado. */
   public static void neobridge$ready() {
      init();
      NEOBRIDGE$NAMED.putAll(RENDER_TYPES);
   }

   public static void init() {
      RENDER_TYPES = ImmutableMap.copyOf(NEOBRIDGE$NAMED);
   }
}
