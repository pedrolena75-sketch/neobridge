package dev.neobridge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.neobridge.event.BridgeEventBus;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * AddSectionGeometryEvent: os renderers sao pedidos na thread do cliente, quando a seccao entra na fila, e correm depois
 * na thread que monta a malha. Com Sodium o ponto de entrada e o FabricLevelRenderHooks; sem ele, a SectionCompiler vanilla.
 */
public final class SectionGeometry {
   /** So para o caminho vanilla, que nao tem por onde levar a lista ate a thread de compilacao. */
   private static final Map<Long, List<AddSectionGeometryEvent.AdditionalSectionRenderer>> PENDING = new ConcurrentHashMap<>();

   private SectionGeometry() {
   }

   public static List<AddSectionGeometryEvent.AdditionalSectionRenderer> gather(Level level, BlockPos origin) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (level == null || !bus.hasListeners(AddSectionGeometryEvent.class)) {
         return List.of();
      }

      return bus.post(new AddSectionGeometryEvent(origin.immutable(), level)).getAdditionalRenderers();
   }

   public static void render(List<?> renderers, Function<RenderType, VertexConsumer> layers, BlockAndTintGetter region) {
      if (!renderers.isEmpty()) {
         AddSectionGeometryEvent.SectionRenderingContext context = new AddSectionGeometryEvent.SectionRenderingContext(layers, region, new PoseStack());

         for (Object renderer : renderers) {
            if (renderer instanceof AddSectionGeometryEvent.AdditionalSectionRenderer section) {
               section.render(context);
            }
         }
      }
   }

   public static void stash(long section, List<AddSectionGeometryEvent.AdditionalSectionRenderer> renderers) {
      if (renderers.isEmpty()) {
         PENDING.remove(section);
      } else {
         PENDING.put(section, renderers);
      }
   }

   public static List<AddSectionGeometryEvent.AdditionalSectionRenderer> take(long section) {
      List<AddSectionGeometryEvent.AdditionalSectionRenderer> renderers = PENDING.remove(section);
      return renderers == null ? List.of() : renderers;
   }
}
