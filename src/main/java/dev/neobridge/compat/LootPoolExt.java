package dev.neobridge.compat;

import net.minecraft.world.level.storage.loot.LootPool;

/**
 * Os nomes de pools de loot sao do NeoForge; o vanilla nao os guarda. Ficam como metodos default de interface e nao
 * como metodos de mixin de proposito: um metodo de mixin conta como overwrite, e o Mixin saltava entao o do
 * Porting Lib Loot, que implementa os nomes a serio ("Method overwrite conflict for getName"). Assim o NeoBridge so
 * garante que o metodo existe, e quem o implementar de verdade ganha, porque metodo de classe vence default.
 */
public final class LootPoolExt {
   private LootPoolExt() {
   }

   public interface Named {
      default String getName() {
         return null;
      }
   }

   public interface BuilderNamed {
      default LootPool.Builder name(String name) {
         return (LootPool.Builder)(Object)this;
      }
   }
}
