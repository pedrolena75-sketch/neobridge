package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** O NeoForge procura o mapa pelo item e nao pelo numero, para os mapas dos mods (getCustomMapData) darem os seus dados. */
public final class MapStackMixins {
   private MapStackMixins() {
   }

   @Mixin(ServerEntity.class)
   public abstract static class Framed {
      @WrapOperation(
         method = "sendChanges",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/MapItem;getSavedData(Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;")
      )
      private MapItemSavedData neobridge$byStack(MapId id, Level level, Operation<MapItemSavedData> original, @Local ItemStack stack) {
         return MapItem.getSavedData(stack, level);
      }
   }

   @Mixin(ServerPlayer.class)
   public abstract static class Carried {
      @WrapOperation(
         method = "synchronizeSpecialItemUpdates",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/MapItem;getSavedData(Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;")
      )
      private MapItemSavedData neobridge$byStack(MapId id, Level level, Operation<MapItemSavedData> original, @Local(argsOnly = true) ItemStack stack) {
         return MapItem.getSavedData(stack, level);
      }
   }

   @Mixin(ItemFrame.class)
   public abstract static class Unframed {
      @WrapOperation(
         method = "removeFramedMap",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/MapItem;getSavedData(Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;")
      )
      private MapItemSavedData neobridge$byStack(MapId id, Level level, Operation<MapItemSavedData> original, @Local(argsOnly = true) ItemStack stack) {
         return MapItem.getSavedData(stack, level);
      }
   }
}
