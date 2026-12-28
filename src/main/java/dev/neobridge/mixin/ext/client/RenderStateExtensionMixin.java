package dev.neobridge.mixin.ext.client;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.util.context.ContextKey;
import net.neoforged.neoforge.client.extensions.IRenderStateExtension;
import dev.neobridge.ext.RenderStateData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** No NeoForge estas classes herdam do BaseRenderState; aqui ganham o mesmo por mixin. */
@Mixin({EntityRenderState.class, MapRenderState.class, MapRenderState.MapDecorationRenderState.class})
public abstract class RenderStateExtensionMixin implements IRenderStateExtension, RenderStateData {
   @Unique
   private Map<ContextKey<?>, Object> neobridge$data;

   @SuppressWarnings("unchecked")
   @Override
   public <T> T getRenderData(ContextKey<T> key) {
      return this.neobridge$data == null ? null : (T)this.neobridge$data.get(key);
   }

   @Override
   public <T> void setRenderData(ContextKey<T> key, T data) {
      if (this.neobridge$data == null) {
         this.neobridge$data = new IdentityHashMap<>();
      }

      if (data == null) {
         this.neobridge$data.remove(key);
      } else {
         this.neobridge$data.put(key, data);
      }
   }

   @Override
   public void neobridge$resetRenderData() {
      this.neobridge$data = null;
   }
}
