package dev.neobridge.ext;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/** O clique direito num bloco pela ordem do NeoForge, igual no servidor e no cliente. */
public final class BlockClicks {
   private BlockClicks() {
   }

   /** O item antes do bloco (chaves de tubos, varinhas...); PASS deixa o clique seguir. */
   public static InteractionResult itemFirst(PlayerInteractEvent.RightClickBlock click, ItemStack stack, UseOnContext context) {
      if (click.getUseItem().isFalse()) {
         return InteractionResult.PASS;
      }

      if (BridgeEventBus.heard(UseItemOnBlockEvent.class)) {
         UseItemOnBlockEvent event = NeoForge.EVENT_BUS.post(new UseItemOnBlockEvent(context, UseItemOnBlockEvent.UsePhase.ITEM_BEFORE_BLOCK));
         if (event.isCanceled()) {
            return event.getCancellationResult();
         }
      }

      return ((IItemExtension)stack.getItem()).onItemUseFirst(stack, context);
   }

   /** Agachado com um item na mao salta o bloco, menos quando os itens deixam ou o evento decide outra coisa. */
   public static boolean skipBlock(boolean skip, PlayerInteractEvent.RightClickBlock click, Player player, BlockPos pos) {
      if (!click.getUseBlock().isDefault()) {
         return click.getUseBlock().isFalse();
      }

      return skip && !(bypasses(player.getMainHandItem(), player, pos) && bypasses(player.getOffhandItem(), player, pos));
   }

   private static boolean bypasses(ItemStack stack, Player player, BlockPos pos) {
      return stack.isEmpty() || ((IItemExtension)stack.getItem()).doesSneakBypassUse(stack, player.level(), pos, player);
   }
}
