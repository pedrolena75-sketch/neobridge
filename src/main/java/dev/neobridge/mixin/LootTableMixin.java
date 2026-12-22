package dev.neobridge.mixin;

import dev.neobridge.loot.GlobalLootModifiers;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LootTable.class)
public abstract class LootTableMixin {
   @Inject(
      method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void neobridge$globalLootModifiers(LootContext context, CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir) {
      cir.setReturnValue(GlobalLootModifiers.apply((LootTable)(Object)this, cir.getReturnValue(), context));
   }
}
