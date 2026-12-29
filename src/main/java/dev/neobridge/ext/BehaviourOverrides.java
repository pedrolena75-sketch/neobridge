package dev.neobridge.ext;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.extensions.IItemExtension;

/** Os metodos de extensao que os mixins so chamam quando um mod os redefine. */
public final class BehaviourOverrides {
   private BehaviourOverrides() {
   }
   public static final Overrides DESTROYED_BY_PLAYER = new Overrides(IBlockExtension.class, "onDestroyedByPlayer", BlockState.class, Level.class, BlockPos.class, Player.class, boolean.class, FluidState.class);
   public static final Overrides CLONE = new Overrides(IBlockExtension.class, "getCloneItemStack", LevelReader.class, BlockPos.class, BlockState.class, boolean.class, Player.class);
   public static final Overrides FORGE_CLONE = new Overrides(IBlockExtension.class, "getCloneItemStack", BlockState.class, HitResult.class, LevelReader.class, BlockPos.class, Player.class);
   public static final Overrides EXPLODED = new Overrides(IBlockExtension.class, "onBlockExploded", BlockState.class, ServerLevel.class, BlockPos.class, Explosion.class);
   public static final Overrides FORGE_EXPLODED = new Overrides(IBlockExtension.class, "onBlockExploded", BlockState.class, Level.class, BlockPos.class, Explosion.class);
   public static final Overrides SOUND = new Overrides(IBlockExtension.class, "getSoundType", BlockState.class, LevelReader.class, BlockPos.class, Entity.class);
   public static final Overrides PATH_TYPE = new Overrides(IBlockExtension.class, "getBlockPathType", BlockState.class, BlockGetter.class, BlockPos.class, Mob.class);
   public static final Overrides ADJACENT_PATH_TYPE = new Overrides(IBlockExtension.class, "getAdjacentBlockPathType", BlockState.class, BlockGetter.class, BlockPos.class, Mob.class, PathType.class);
   public static final Overrides PUSH_DESTROYED = new Overrides(IBlockExtension.class, "onDestroyedByPushReaction", BlockState.class, Level.class, BlockPos.class, Direction.class, FluidState.class);
   public static final Overrides APPLY_ENCHANTMENTS = new Overrides(IItemExtension.class, "applyEnchantments", ItemStack.class, List.class);
   private static Boolean anyAdjacentPath;
   public static final Overrides WEAK_POWER = new Overrides(IBlockExtension.class, "shouldCheckWeakPower", BlockState.class, SignalGetter.class, BlockPos.class, Direction.class);
   public static final Overrides LIGHT = new Overrides(IBlockExtension.class, "getLightEmission", BlockState.class, BlockGetter.class, BlockPos.class);
   public static final Overrides FLUID_OVERLAY = new Overrides(IBlockExtension.class, "shouldDisplayFluidOverlay", BlockState.class, BlockAndTintGetter.class, BlockPos.class, FluidState.class);
   public static final Overrides CAN_EQUIP = new Overrides(IItemExtension.class, "canEquip", ItemStack.class, EquipmentSlot.class, LivingEntity.class);
   public static final Overrides MAX_DAMAGE = new Overrides(IItemExtension.class, "getMaxDamage", ItemStack.class);
   public static final Overrides DAMAGE = new Overrides(IItemExtension.class, "getDamage", ItemStack.class);
   public static final Overrides SET_DAMAGE = new Overrides(IItemExtension.class, "setDamage", ItemStack.class, int.class);
   public static final Overrides DAMAGED = new Overrides(IItemExtension.class, "isDamaged", ItemStack.class);
   public static final Overrides DATA_PACKET = new Overrides(IBlockEntityExtension.class, "onDataPacket", Connection.class, ClientboundBlockEntityDataPacket.class, HolderLookup.Provider.class);

   /** Ha algum bloco ou liquido de mods que mude o caminho de quem passa ao lado? Sem nenhum, os bichos nao pagam a consulta. */
   public static boolean anyAdjacentPath() {
      if (anyAdjacentPath == null) {
         anyAdjacentPath = BuiltInRegistries.BLOCK.stream().anyMatch(ADJACENT_PATH_TYPE::in)
            || BuiltInRegistries.FLUID.keySet().stream().anyMatch(id -> !id.getNamespace().equals("minecraft"));
      }

      return anyAdjacentPath;
   }
}
