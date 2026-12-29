package dev.neobridge.mixin;

import dev.neobridge.loot.GlobalLootModifiers;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LootTable.class)
public abstract class LootTableMixin {
   @org.spongepowered.asm.mixin.Shadow
   @org.spongepowered.asm.mixin.Final
   @org.spongepowered.asm.mixin.Mutable
   private java.util.List<net.minecraft.world.level.storage.loot.LootPool> pools;

   /** Ha mods que juntam grupos diretamente a lista no LootTableLoadEvent (o Galosphere). */
   @Inject(method = "<init>", at = @At("TAIL"))
   private void neobridge$openPools(CallbackInfo ci) {
      this.pools = new java.util.ArrayList<>(this.pools);
   }

   public void addPool(net.minecraft.world.level.storage.loot.LootPool pool) {
      this.pools.add(pool);
   }

   // shortcut: os grupos vao pela ordem ("main" se so ha um, "pool0", "pool1"...); guardar o nome do json se um mod usar nomes seus
   public net.minecraft.world.level.storage.loot.LootPool getPool(String name) {
      for (int i = 0; i < this.pools.size(); i++) {
         if (name.equals(this.pools.size() == 1 ? "main" : "pool" + i)) {
            return this.pools.get(i);
         }
      }

      return null;
   }

   public net.minecraft.world.level.storage.loot.LootPool removePool(String name) {
      net.minecraft.world.level.storage.loot.LootPool pool = this.getPool(name);
      if (pool != null) {
         this.pools.remove(pool);
      }

      return pool;
   }

   @Inject(
      method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void neobridge$globalLootModifiers(LootContext context, CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir) {
      cir.setReturnValue(GlobalLootModifiers.apply((LootTable)(Object)this, cir.getReturnValue(), context));
   }
}
