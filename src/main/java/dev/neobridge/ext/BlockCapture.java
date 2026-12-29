package dev.neobridge.ext;

import java.util.ArrayList;
import java.util.List;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Os campos que o NeoForge acrescenta ao Level para guardar os blocos que um item poe, e o que se faz com eles. */
public final class BlockCapture {
   public boolean capturing;
   public boolean restoring;
   public ArrayList<BlockSnapshot> captured = new ArrayList<>();

   public interface Holder {
      BlockCapture neobridge$capture();

      /** Do SmallExtensionMixins. */
      void markAndNotifyBlock(
         net.minecraft.core.BlockPos pos, net.minecraft.world.level.chunk.LevelChunk chunk, BlockState before, BlockState after, int flags, int recursionLeft
      );
   }

   public static BlockCapture of(Object level) {
      return ((Holder)level).neobridge$capture();
   }

   /** CommonHooks.onPlaceItemIntoWorld: os blocos postos so avisam os vizinhos depois de os mods dizerem que sim. */
   public static InteractionResult use(UseOnContext context, java.util.function.Supplier<InteractionResult> use) {
      Level level = context.getLevel();
      ItemStack stack = context.getItemInHand();
      if (level.isClientSide || stack.getItem() instanceof BucketItem || !BridgeEventBus.heard(BlockEvent.EntityMultiPlaceEvent.class)) {
         return use.get();
      }

      BlockCapture state = of(level);
      if (state.capturing) {
         return use.get();
      }

      int size = stack.getCount();
      DataComponentMap components = stack.getComponents();
      InteractionResult result;
      List<BlockSnapshot> placed;
      state.capturing = true;
      try {
         result = use.get();
      } finally {
         state.capturing = false;
         placed = List.copyOf(state.captured);
         state.captured.clear();
      }

      if (placed.isEmpty()) {
         return result;
      }

      if (result.consumesAction()) {
         int newSize = stack.getCount();
         DataComponentMap newComponents = stack.getComponents();
         stack.setCount(size);
         stack.applyComponents(components);
         Direction side = context.getClickedFace();
         boolean refused = placed.size() > 1
            ? EventHooks.onMultiBlockPlace(context.getPlayer(), placed, side)
            : EventHooks.onBlockPlace(context.getPlayer(), placed.get(0), side);
         if (refused) {
            state.restoring = true;
            try {
               for (BlockSnapshot snapshot : placed.reversed()) {
                  snapshot.restore(snapshot.getFlags() | Block.UPDATE_CLIENTS);
               }
            } finally {
               state.restoring = false;
            }

            return InteractionResult.FAIL;
         }

         stack.setCount(newSize);
         stack.applyComponents(newComponents);
      }

      // tambem quando o item diz que nao fez nada: no NeoForge estes blocos ficavam por avisar
      for (BlockSnapshot snapshot : placed) {
         BlockState before = snapshot.getState();
         BlockState now = level.getBlockState(snapshot.getPos());
         now.onPlace(level, snapshot.getPos(), before, false);
         ((Holder)level).markAndNotifyBlock(snapshot.getPos(), level.getChunkAt(snapshot.getPos()), before, now, snapshot.getFlags(), 512);
      }

      return result;
   }
}
