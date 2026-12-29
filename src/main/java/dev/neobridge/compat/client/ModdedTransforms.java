package dev.neobridge.compat.client;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.world.item.ItemDisplayContext;

/** As posicoes dos ItemTransforms para os contextos de desenho que os mods juntam ao ItemDisplayContext. */
public interface ModdedTransforms {
   ThreadLocal<Map<ItemDisplayContext, ItemTransform>> PENDING = new ThreadLocal<>();

   Map<ItemDisplayContext, ItemTransform> neobridge$modded();

   void neobridge$setModded(Map<ItemDisplayContext, ItemTransform> modded);

   /** O componente que o NeoForge junta ao record. Os mods chegam ca pelo LateLink. */
   default ImmutableMap<ItemDisplayContext, ItemTransform> moddedTransforms() {
      return this.neobridge$modded() == null ? ImmutableMap.of() : ImmutableMap.copyOf(this.neobridge$modded());
   }

   /** Para o construtor do NeoForge (ver JarPatcher.CTOR_ARG_ADAPTERS): guarda o ultimo argumento ate o vanilla acabar. */
   static ItemTransform pending(ItemTransform last, ImmutableMap<ItemDisplayContext, ItemTransform> modded) {
      PENDING.set(modded);
      return last;
   }

   static Map<ItemDisplayContext, ItemTransform> takePending() {
      Map<ItemDisplayContext, ItemTransform> modded = PENDING.get();
      PENDING.remove();
      return modded;
   }
}
