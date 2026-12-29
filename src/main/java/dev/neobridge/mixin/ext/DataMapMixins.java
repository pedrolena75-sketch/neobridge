package dev.neobridge.mixin.ext;

import com.google.common.collect.BiMap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.common.MonsterRoomHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Os sitios do jogo que o NeoForge passa a ler dos data maps (ver DataMapHooks e MonsterRoomHooks). */
public final class DataMapMixins {
   private DataMapMixins() {
   }
   @Mixin(WeatheringCopper.class)
   public interface Copper {
      @WrapOperation(method = "getPrevious(Lnet/minecraft/world/level/block/Block;)Ljava/util/Optional;", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/BiMap;get(Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
      private static Object neobridge$previous(BiMap<?, ?> map, Object block, Operation<Object> original) {
         return DataMapHooks.getPreviousOxidizedStage((Block)block);
      }

      @WrapOperation(method = "getFirst(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/BiMap;get(Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
      private static Object neobridge$first(BiMap<?, ?> map, Object block, Operation<Object> original) {
         return DataMapHooks.getPreviousOxidizedStage((Block)block);
      }

      @WrapOperation(method = "getNext(Lnet/minecraft/world/level/block/Block;)Ljava/util/Optional;", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/BiMap;get(Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
      private static Object neobridge$next(BiMap<?, ?> map, Object block, Operation<Object> original) {
         return DataMapHooks.getNextOxidizedStage((Block)block);
      }
   }

   @Mixin(HoneycombItem.class)
   public abstract static class Wax {
      @WrapOperation(method = "getWaxed", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/BiMap;get(Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
      private static Object neobridge$waxed(BiMap<?, ?> map, Object block, Operation<Object> original) {
         return DataMapHooks.getBlockWaxed((Block)block);
      }
   }

   @Mixin(AxeItem.class)
   public abstract static class Unwax {
      @WrapOperation(method = "evaluateNewBlockState", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/BiMap;get(Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
      private Object neobridge$unwaxed(BiMap<?, ?> map, Object block, Operation<Object> original) {
         return DataMapHooks.getBlockUnwaxed((Block)block);
      }
   }

   @Mixin(MonsterRoomFeature.class)
   public abstract static class Rooms {
      @WrapMethod(method = "randomEntityId")
      private EntityType<?> neobridge$mob(RandomSource random, Operation<EntityType<?>> original) {
         EntityType<?> mob = MonsterRoomHooks.neobridge$random(random);
         return mob == null ? original.call(random) : mob;
      }
   }
}
