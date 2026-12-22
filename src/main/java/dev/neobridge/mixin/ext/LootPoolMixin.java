package dev.neobridge.mixin.ext;

import dev.neobridge.compat.LootPoolExt;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LootPool.class)
public abstract class LootPoolMixin implements LootPoolExt.Named {
   @Shadow
   @Final
   private NumberProvider rolls;
   @Shadow
   @Final
   private NumberProvider bonusRolls;

   public NumberProvider getRolls() {
      return this.rolls;
   }

   public NumberProvider getBonusRolls() {
      return this.bonusRolls;
   }
}
