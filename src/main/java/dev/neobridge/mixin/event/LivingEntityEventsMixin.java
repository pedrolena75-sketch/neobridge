package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eventos de entidades vivas: drops, queda, empurrao, dano (pre), uso de itens e visibilidade. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEventsMixin {
   @Shadow
   protected int lastHurtByPlayerTime;
   @Shadow
   protected net.minecraft.world.entity.player.Player lastHurtByPlayer;
   @Shadow
   protected ItemStack useItem;

   @Shadow
   public abstract ItemStack getItemInHand(InteractionHand hand);

   @Shadow
   public abstract int getUseItemRemainingTicks();

   private static BridgeEventBus neobridge$bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   private LivingEntity neobridge$self() {
      return (LivingEntity)(Object)this;
   }

   /**
    * O LivingDeathEvent dispara aqui, no die, como no Forge. Antes vinha do ALLOW_DEATH do Fabric, que e um redirect
    * ao isDead() feito antes de o totem da imortalidade ser consultado: a entidade era dada como morta e o evento
    * disparava na mesma, mesmo quando o totem a salvava logo a seguir.
    */
   @Inject(method = "die", at = @At("HEAD"), cancellable = true)
   private void neobridge$dying(DamageSource source, CallbackInfo ci) {
      if (neobridge$bus().hasListeners(LivingDeathEvent.class)
         && neobridge$bus().post(new LivingDeathEvent(this.neobridge$self(), source)).isCanceled()) {
         ci.cancel();
      }
   }

   /** A lista de drops que o NeoBridge comecou a capturar nesta morte (null se a captura e de outro). */
   @Unique
   private Collection<ItemEntity> neobridge$ownDrops;

   /**
    * O Porting Lib (mods Fabric como o Mowzie's Mobs) captura os drops pelo mesmo captureDrops da Entity, que e partilhado.
    * O NeoBridge so comeca uma captura se ninguem a comecou, e no fim so a tira se for a sua: antes tirava sempre (mesmo
    * sem mods NeoForge interessados), o Porting Lib recebia null e o jogo fechava quando um mob morria.
    */
   @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
   private void neobridge$captureDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
      this.neobridge$ownDrops = null;
      if (neobridge$bus().hasListeners(LivingDropsEvent.class) && ((IEntityExtension)this).captureDrops() == null) {
         this.neobridge$ownDrops = new ArrayList<>();
         ((IEntityExtension)this).captureDrops(this.neobridge$ownDrops);
      }
   }

   @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
   private void neobridge$fireDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
      Collection<ItemEntity> own = this.neobridge$ownDrops;
      this.neobridge$ownDrops = null;
      if (!neobridge$bus().hasListeners(LivingDropsEvent.class)) {
         return;
      }

      Collection<ItemEntity> drops = ((IEntityExtension)this).captureDrops();
      if (drops == null) {
         // quem capturou ja largou os drops
         return;
      }

      boolean canceled = neobridge$bus().post(new LivingDropsEvent(this.neobridge$self(), source, drops, this.lastHurtByPlayerTime > 0)).isCanceled();
      if (drops == own) {
         ((IEntityExtension)this).captureDrops(null);
         if (!canceled) {
            drops.forEach(level::addFreshEntity);
         }
      } else if (canceled) {
         // a captura e de outro sistema, que larga o que ficar na lista
         drops.clear();
      }
   }

   /**
    * O LivingExperienceDropEvent nunca disparava: os mods que mudam a experiencia que um mob larga (ou que a cortam)
    * nao tinham por onde. E o mesmo sitio onde o NeoForge o dispara, mesmo antes de a experiencia ir para o mundo.
    */
   @WrapOperation(
      method = "dropExperience",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;getExperienceReward(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)I"
      )
   )
   private int neobridge$xpDrop(LivingEntity self, ServerLevel level, Entity killer, Operation<Integer> original) {
      int xp = original.call(self, level, killer);
      if (!neobridge$bus().hasListeners(LivingExperienceDropEvent.class)) {
         return xp;
      }

      LivingExperienceDropEvent event = neobridge$bus().post(new LivingExperienceDropEvent(self, this.lastHurtByPlayer, xp));
      return event.isCanceled() ? 0 : event.getDroppedExperience();
   }

   @WrapMethod(method = "causeFallDamage")
   private boolean neobridge$fall(float distance, float multiplier, DamageSource source, Operation<Boolean> original) {
      if (!neobridge$bus().hasListeners(LivingFallEvent.class)) {
         return original.call(distance, multiplier, source);
      }

      LivingFallEvent event = neobridge$bus().post(new LivingFallEvent(this.neobridge$self(), distance, multiplier));
      return event.isCanceled() ? false : original.call(event.getDistance(), event.getDamageMultiplier(), source);
   }

   @WrapMethod(method = "knockback")
   private void neobridge$knockback(double strength, double x, double z, Operation<Void> original) {
      if (!neobridge$bus().hasListeners(LivingKnockBackEvent.class)) {
         original.call(strength, x, z);
         return;
      }

      LivingKnockBackEvent event = neobridge$bus().post(new LivingKnockBackEvent(this.neobridge$self(), (float)strength, x, z));
      if (!event.isCanceled()) {
         original.call((double)event.getStrength(), event.getRatioX(), event.getRatioZ());
      }
   }

   @WrapMethod(method = "actuallyHurt")
   private void neobridge$damagePre(DamageSource source, float amount, Operation<Void> original) {
      if (!this.neobridge$self().level().isClientSide()
         && neobridge$bus().hasListeners(net.neoforged.neoforge.event.entity.living.ForgeLivingDamageEvent.class)) {
         var event = neobridge$bus().post(new net.neoforged.neoforge.event.entity.living.ForgeLivingDamageEvent(this.neobridge$self(), source, amount));
         if (event.isCanceled()) {
            return;
         }

         amount = event.getAmount();
      }

      if (this.neobridge$self().level().isClientSide() || !neobridge$bus().hasListeners(LivingDamageEvent.Pre.class)) {
         original.call(source, amount);
         return;
      }

      DamageContainer container = new DamageContainer(source, amount);
      neobridge$bus().post(new LivingDamageEvent.Pre(this.neobridge$self(), container));
      original.call(source, container.getNewDamage());
   }

   @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
   private void neobridge$visibility(Entity looking, CallbackInfoReturnable<Double> cir) {
      if (neobridge$bus().hasListeners(LivingEvent.LivingVisibilityEvent.class)) {
         cir.setReturnValue(neobridge$bus().post(new LivingEvent.LivingVisibilityEvent(this.neobridge$self(), looking, cir.getReturnValue())).getVisibilityModifier());
      }
   }

   @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
   private void neobridge$useStart(InteractionHand hand, CallbackInfo ci) {
      if (neobridge$bus().hasListeners(LivingEntityUseItemEvent.Start.class)) {
         ItemStack stack = this.getItemInHand(hand);
         if (!stack.isEmpty()
            && neobridge$bus().post(new LivingEntityUseItemEvent.Start(this.neobridge$self(), stack, stack.getUseDuration(this.neobridge$self()))).isCanceled()) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "updateUsingItem", at = @At("HEAD"), cancellable = true)
   private void neobridge$useTick(ItemStack stack, CallbackInfo ci) {
      if (neobridge$bus().hasListeners(LivingEntityUseItemEvent.Tick.class)
         && neobridge$bus().post(new LivingEntityUseItemEvent.Tick(this.neobridge$self(), stack, this.getUseItemRemainingTicks())).isCanceled()) {
         this.neobridge$self().stopUsingItem();
         ci.cancel();
      }
   }

   @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
   private void neobridge$useStop(CallbackInfo ci) {
      if (!this.useItem.isEmpty()
         && neobridge$bus().hasListeners(LivingEntityUseItemEvent.Stop.class)
         && neobridge$bus().post(new LivingEntityUseItemEvent.Stop(this.neobridge$self(), this.useItem, this.getUseItemRemainingTicks())).isCanceled()) {
         ci.cancel();
      }
   }
}
