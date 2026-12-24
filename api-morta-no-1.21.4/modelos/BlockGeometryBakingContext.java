package net.neoforged.neoforge.client.model.geometry;

import dev.neobridge.client.GeometryLoaders;
import net.minecraft.client.renderer.block.model.BlockModel;
import org.jetbrains.annotations.Nullable;

/** O campo customData do BlockModel do NeoForge: aqui so da acesso a geometria que o JSON declarou. */
public class BlockGeometryBakingContext {
   private final BlockModel owner;

   public BlockGeometryBakingContext(BlockModel owner) {
      this.owner = owner;
   }

   public boolean hasCustomGeometry() {
      return this.getCustomGeometry() != null;
   }

   @Nullable
   public IUnbakedGeometry<?> getCustomGeometry() {
      BlockModel model = GeometryLoaders.withGeometry(this.owner);
      return model == null ? null : ((GeometryLoaders.Holder)model).neobridge$ownGeometry();
   }
}
