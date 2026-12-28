package net.neoforged.neoforge.client.model;

import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;

public interface IQuadTransformer {
   int STRIDE = 8;
   int POSITION = 0;
   int COLOR = 3;
   int UV0 = 4;
   /** O formato de bloco nao tem overlay (como no NeoForge: -1); o 5 e o v da textura. */
   int UV1 = -1;
   int UV2 = 6;
   int NORMAL = 7;

   void processInPlace(BakedQuad quad);

   default void processInPlace(List<BakedQuad> quads) {
      for (BakedQuad quad : quads) {
         this.processInPlace(quad);
      }
   }

   default BakedQuad process(BakedQuad quad) {
      BakedQuad copy = new BakedQuad(quad.getVertices().clone(), quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.getLightEmission());
      this.processInPlace(copy);
      return copy;
   }

   default List<BakedQuad> process(List<BakedQuad> inputs) {
      return inputs.stream().map(this::process).toList();
   }

   default IQuadTransformer andThen(IQuadTransformer other) {
      return quad -> {
         this.processInPlace(quad);
         other.processInPlace(quad);
      };
   }
}
