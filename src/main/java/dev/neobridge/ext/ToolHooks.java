package dev.neobridge.ext;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.event.EventHooks;

public final class ToolHooks {
   private ToolHooks() {
   }

   /** Em que e que os mods dizem que a ferramenta transforma o bloco: o proprio estado se nao dizem nada, null se o impedem. */
   public static BlockState modified(BlockState state, UseOnContext context, ItemAbility ability) {
      BlockState fromEvent = EventHooks.onToolUse(state, context, ability, false);
      if (fromEvent != state) {
         return fromEvent;
      }

      BlockState own = ((IBlockExtension)state.getBlock()).getToolModifiedState(state, context, ability, false);
      return own == null ? state : own;
   }
}
