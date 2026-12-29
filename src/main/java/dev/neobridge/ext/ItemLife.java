package dev.neobridge.ext;

/** O ItemEntity.lifespan do NeoForge: quantos ticks o item fica no chao. */
public interface ItemLife {
   int neobridge$lifespan();

   void neobridge$lifespan(int ticks);
}
