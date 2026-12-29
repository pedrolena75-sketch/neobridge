package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.ext.ItemLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Quanto tempo um item fica no chao: o que o item diz (getEntityLifespan), o que o mod escreve no lifespan e o
 * ItemExpireEvent. O discard apanhado e o segundo do tick (ordinal 1), o do fim da vida; o primeiro e o do item vazio.
 */
@Mixin(ItemEntity.class)
public abstract class ItemExpireMixin implements ItemLife {
   @Shadow
   private int age;
   @Unique
   private int neobridge$lifespan = 6000;

   @Shadow
   public abstract ItemStack getItem();

   @Override
   public int neobridge$lifespan() {
      return this.neobridge$lifespan;
   }

   @Override
   public void neobridge$lifespan(int ticks) {
      this.neobridge$lifespan = ticks;
   }

   @Inject(method = "<init>(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;DDD)V", at = @At("RETURN"))
   private void neobridge$fromItem(Level level, double x, double y, double z, ItemStack stack, double dx, double dy, double dz, CallbackInfo ci) {
      this.neobridge$lifespan = ((IItemStackExtension)(Object)stack).getEntityLifespan(level);
   }

   @Inject(method = "<init>(Lnet/minecraft/world/entity/item/ItemEntity;)V", at = @At("RETURN"))
   private void neobridge$copy(ItemEntity other, CallbackInfo ci) {
      this.neobridge$lifespan = ((ItemLife)other).neobridge$lifespan();
   }

   @ModifyConstant(method = {"tick", "isMergable"}, constant = @Constant(intValue = 6000))
   private int neobridge$limit(int normal) {
      return this.neobridge$lifespan;
   }

   @ModifyConstant(method = "makeFakeItem", constant = @Constant(intValue = 5999))
   private int neobridge$fake(int normal) {
      return this.neobridge$lifespan - 1;
   }

   @WrapOperation(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V", ordinal = 1)
   )
   private void neobridge$expire(ItemEntity item, Operation<Void> original) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ItemExpireEvent.class)) {
         ItemExpireEvent event = bus.post(new ItemExpireEvent(item));
         if (event.isCanceled()) {
            this.age = 0; // o mod ficou com ele: comeca a contar de novo
            return;
         }

         if (event.getExtraLife() > 0) {
            // a idade grava-se num short, e 32767 quer dizer "nunca se apanha"
            this.neobridge$lifespan = Math.min(this.neobridge$lifespan + event.getExtraLife(), Short.MAX_VALUE - 1);
            if (this.age < this.neobridge$lifespan) {
               return;
            }
         }
      }

      original.call(item);
   }

   @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
   private void neobridge$save(CompoundTag tag, CallbackInfo ci) {
      if (this.neobridge$lifespan != 6000) {
         tag.putInt("Lifespan", this.neobridge$lifespan);
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
   private void neobridge$load(CompoundTag tag, CallbackInfo ci) {
      if (tag.contains("Lifespan")) {
         this.neobridge$lifespan = tag.getInt("Lifespan");
      }
   }
}
