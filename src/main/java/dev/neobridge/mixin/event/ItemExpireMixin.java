package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Quanto tempo um item fica no chao: o campo lifespan do NeoForge, que cada item pode dar (getEntityLifespan), e o
 * ItemExpireEvent quando ele acaba. O campo e publico e com este nome porque os mods o leem diretamente, tambem pelas
 * subclasses deles.
 */
@Mixin(ItemEntity.class)
public abstract class ItemExpireMixin {
   @Shadow
   private int age;
   public int lifespan = 6000;

   @Shadow
   public abstract ItemStack getItem();

   @Inject(method = "<init>(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;DDD)V", at = @At("RETURN"))
   private void neobridge$fromItem(Level level, double x, double y, double z, ItemStack stack, double dx, double dy, double dz, CallbackInfo ci) {
      this.lifespan = ((IItemStackExtension)(Object)stack).getEntityLifespan(level);
   }

   @Inject(method = "<init>(Lnet/minecraft/world/entity/item/ItemEntity;)V", at = @At("RETURN"))
   private void neobridge$copy(ItemEntity other, CallbackInfo ci) {
      this.lifespan = ((ItemExpireMixin)(Object)other).lifespan;
   }

   @ModifyConstant(method = "tick", constant = @Constant(intValue = 6000))
   private int neobridge$lifespan(int normal) {
      return this.lifespan;
   }

   /** O segundo discard do tick (ordinal 1) e o do fim da vida; o primeiro e o do item vazio. */
   @WrapOperation(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V", ordinal = 1)
   )
   private void neobridge$expire(ItemEntity item, Operation<Void> original) {
      this.lifespan = Mth.clamp(this.lifespan + NeoForge.EVENT_BUS.post(new ItemExpireEvent(item)).getExtraLife(), 0, Short.MAX_VALUE - 1);
      if (this.age >= this.lifespan) {
         original.call(item);
      }
   }

   @ModifyConstant(method = "makeFakeItem", constant = @Constant(intValue = 5999))
   private int neobridge$fake(int normal) {
      return ((IItemStackExtension)(Object)this.getItem()).getEntityLifespan(((ItemEntity)(Object)this).level()) - 1;
   }

   @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
   private void neobridge$save(CompoundTag tag, CallbackInfo ci) {
      tag.putInt("Lifespan", this.lifespan);
   }

   @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
   private void neobridge$load(CompoundTag tag, CallbackInfo ci) {
      if (tag.contains("Lifespan")) {
         this.lifespan = tag.getInt("Lifespan");
      }
   }
}
