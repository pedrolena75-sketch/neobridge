package dev.neobridge;

import java.lang.reflect.Method;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

/**
 * O que arde no Minecraft sai de duas tabelas privadas do FireBlock, cheias no arranque com os blocos do jogo base. Um
 * mod do NeoForge nao escreve nessas tabelas: redefine getFlammability no bloco dele e conta que o jogo lhe pergunte.
 * No Fabric ninguem pergunta, por isso a madeira dele nao ardia e nao havia erro nenhum a dizer porque.
 *
 * <p>Aqui pergunta-se nos uma vez, no fim do arranque, e escreve-se a resposta no registo do Fabric -- que e o que o
 * FireBlock ja consulta. Assim nao ha mixin novo a disputar o FireBlock com a Fabric API.
 */
public final class FireBridge {
   private FireBridge() {
   }

   public static void install() {
      int postos = 0;
      for (Block block : BuiltInRegistries.BLOCK) {
         FlammableBlockRegistry.Entry ja = FlammableBlockRegistry.getDefaultInstance().get(block);
         if (ja != null && (ja.getBurnChance() > 0 || ja.getSpreadChance() > 0)) {
            continue; // o vanilla ou um mod Fabric ja disse o que este bloco faz
         }

         if (!redefinido(block, "getFlammability") && !redefinido(block, "getFireSpreadSpeed")) {
            continue;
         }

         try {
            BlockState estado = block.defaultBlockState();
            IBlockExtension ext = (IBlockExtension)block;
            // shortcut: le-se um valor so, sem mundo nem posicao, porque o registo do Fabric guarda um numero fixo por
            // bloco; um bloco cuja inflamabilidade mude com o sitio fica pelo valor de base. Para esses seria preciso
            // um mixin no FireBlock, e nenhum mod conhecido precisa disso.
            // o "burn" do Fabric e a facilidade de pegar (igniteOdds) e o "spread" a de se consumir (burnOdds)
            int queima = ext.getFlammability(estado, (BlockGetter)null, (BlockPos)null, Direction.UP);
            int espalha = ext.getFireSpreadSpeed(estado, (BlockGetter)null, (BlockPos)null, Direction.UP);
            if (queima > 0 || espalha > 0) {
               FlammableBlockRegistry.getDefaultInstance().add(block, espalha, queima);
               postos++;
            }
         } catch (RuntimeException | LinkageError e) {
            // o mod quis o mundo ou a posicao para responder; fica de fora em vez de rebentar o arranque
            NeoBridge.LOG.debug("Fogo: {} nao soube responder sem mundo ({})", block, e.toString());
         }
      }

      if (postos > 0) {
         NeoBridge.LOG.info("Fogo: {} bloco(s) de mods passaram a arder como o mod pediu", postos);
      }
   }

   /** Verdade se a classe do bloco redefiniu o metodo, em vez de ficar pelo corpo que a interface traz. */
   private static boolean redefinido(Block block, String nome) {
      try {
         Method m = block.getClass().getMethod(nome, BlockState.class, BlockGetter.class, BlockPos.class, Direction.class);
         return m.getDeclaringClass() != IBlockExtension.class;
      } catch (NoSuchMethodException | RuntimeException e) {
         return false;
      }
   }
}
