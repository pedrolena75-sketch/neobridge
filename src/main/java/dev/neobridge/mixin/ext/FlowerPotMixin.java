package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.compat.FlowerPotExt;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowerPotBlock.class)
public abstract class FlowerPotMixin implements FlowerPotExt {
   @Unique
   private Pending neobridge$fromMod;
   @Unique
   private final Map<ResourceLocation, Supplier<? extends Block>> neobridge$fullPots = new ConcurrentHashMap<>();

   @Inject(method = "<init>", at = @At("TAIL"))
   private void neobridge$takeFromMod(CallbackInfo ci) {
      this.neobridge$fromMod = PENDING.get();
      PENDING.remove();
   }

   @Override
   public Pending neobridge$fromMod() {
      return this.neobridge$fromMod;
   }

   @Override
   public Map<ResourceLocation, Supplier<? extends Block>> neobridge$fullPots() {
      return this.neobridge$fullPots;
   }

   @ModifyExpressionValue(
      method = {"useWithoutItem", "getCloneItemStack", "isEmpty", "getPotted", "randomTick"},
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/FlowerPotBlock;potted:Lnet/minecraft/world/level/block/Block;")
   )
   private Block neobridge$lazyFlower(Block potted) {
      return this.neobridge$fromMod == null ? potted : this.neobridge$fromMod.flower().get();
   }

   @ModifyExpressionValue(method = "useItemOn", at = @At(value = "INVOKE", target = "Ljava/util/Map;getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
   private Object neobridge$pottedByMods(Object potted, @Local(argsOnly = true) ItemStack stack) {
      FlowerPotBlock empty = this.getEmptyPot();
      Supplier<? extends Block> full = stack.getItem() instanceof BlockItem item
         ? ((FlowerPotExt)empty).neobridge$fullPots().get(BuiltInRegistries.BLOCK.getKey(item.getBlock()))
         : null;
      return full != null ? full.get() : empty == Blocks.FLOWER_POT ? potted : Blocks.AIR;
   }

   @ModifyExpressionValue(
      method = "useWithoutItem", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;FLOWER_POT:Lnet/minecraft/world/level/block/Block;")
   )
   private Block neobridge$ownEmptyPot(Block pot) {
      return this.getEmptyPot();
   }
}
