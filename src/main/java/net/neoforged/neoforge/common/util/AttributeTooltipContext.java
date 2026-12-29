package net.neoforged.neoforge.common.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public interface AttributeTooltipContext extends Item.TooltipContext {
   Player player();

   TooltipFlag flag();

   static AttributeTooltipContext of(Player player, Item.TooltipContext context, TooltipFlag flag) {
      return new AttributeTooltipContext() {
         @Override
         public Player player() {
            return player;
         }

         @Override
         public TooltipFlag flag() {
            return flag;
         }

         @Override
         public HolderLookup.Provider registries() {
            return context.registries();
         }

         @Override
         public float tickRate() {
            return context.tickRate();
         }

         @Override
         public MapItemSavedData mapData(MapId id) {
            return context.mapData(id);
         }
      };
   }
}
