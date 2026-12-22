package net.neoforged.neoforge.common.extensions;

import dev.neobridge.ext.MenuBridge;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public interface IPlayerExtension {
   private Player self() {
      return (Player)this;
   }

   default OptionalInt openMenu(MenuProvider menuProvider, BlockPos pos) {
      return this.openMenu(menuProvider, buf -> buf.writeBlockPos(pos));
   }

   default OptionalInt openMenu(MenuProvider menuProvider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
      return MenuBridge.openMenu(this.self(), menuProvider, extraDataWriter);
   }

   default boolean mayFly() {
      return this.self().getAbilities().mayfly;
   }

   default boolean isFakePlayer() {
      return this.self() instanceof net.fabricmc.fabric.api.entity.FakePlayer;
   }

   default float getDigSpeed(BlockState state, BlockPos pos) {
      return this.self().getDestroySpeed(state);
   }

   default boolean hasCorrectToolForDrops(BlockState state, net.minecraft.world.level.Level level, BlockPos pos) {
      return !state.requiresCorrectToolForDrops() || this.self().hasCorrectToolForDrops(state);
   }
}
