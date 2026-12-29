package dev.neobridge.bridge;

import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** O que o RightClickBlock respondeu para este clique: usar ou nao o bloco, usar ou nao o item. */
public final class BlockClicks {
   private static final ThreadLocal<PlayerInteractEvent.RightClickBlock> LAST = new ThreadLocal<>();

   private BlockClicks() {
   }

   public static void answered(PlayerInteractEvent.RightClickBlock event) {
      if (event.getUseBlock().isDefault() && event.getUseItem().isDefault()) {
         LAST.remove();
      } else {
         LAST.set(event);
      }
   }

   private static PlayerInteractEvent.RightClickBlock of(BlockHitResult hit) {
      PlayerInteractEvent.RightClickBlock event = LAST.get();
      return event != null && event.getHitVec() == hit ? event : null;
   }

   public static boolean itemDenied(BlockHitResult hit) {
      PlayerInteractEvent.RightClickBlock event = of(hit);
      return event != null && event.getUseItem().isFalse();
   }

   /** Agachado com um item na mao o bloco nao e usado, a nao ser que o evento diga outra coisa. */
   public static boolean skipBlock(boolean vanilla, BlockHitResult hit) {
      PlayerInteractEvent.RightClickBlock event = of(hit);
      TriState answer = event == null ? TriState.DEFAULT : event.getUseBlock();
      return answer.isDefault() ? vanilla : answer.isFalse();
   }
}
