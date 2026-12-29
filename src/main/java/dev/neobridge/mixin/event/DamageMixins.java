package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.ext.DamageState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O caminho do dano do NeoForge, passo a passo (ver DamageState). */
public final class DamageMixins {
   private DamageMixins() {
   }

   @Mixin(LivingEntity.class)
   public abstract static class Living implements DamageState.Holder {
      @Shadow
      protected float lastHurt;
      @Unique
      private final DamageState neobridge$damage = new DamageState();

      @Override
      public DamageState neobridge$damage() {
         return this.neobridge$damage;
      }

      /** Saia por onde sair, a pilha fica como estava. */
      @WrapMethod(method = "hurtServer")
      private boolean neobridge$sequence(ServerLevel level, DamageSource source, float amount, Operation<Boolean> original) {
         int size = this.neobridge$damage.containers.size();
         try {
            return original.call(level, source, amount);
         } finally {
            this.neobridge$damage.containers.setSize(size);
         }
      }

      @Inject(
         method = "hurtServer",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z", ordinal = 0),
         cancellable = true
      )
      private void neobridge$incoming(
         ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) LocalFloatRef damage
      ) {
         DamageContainer container = this.neobridge$damage.containers.push(new DamageContainer(source, amount));
         if (BridgeEventBus.heard(LivingIncomingDamageEvent.class)) {
            if (NeoForge.EVENT_BUS.post(new LivingIncomingDamageEvent((LivingEntity)(Object)this, container)).isCanceled()) {
               cir.setReturnValue(false);
            }

            damage.set(container.getNewDamage());
         }
      }

      @WrapOperation(
         method = "hurtServer",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isDamageSourceBlocked(Lnet/minecraft/world/damagesource/DamageSource;)Z")
      )
      private boolean neobridge$shield(LivingEntity self, DamageSource source, Operation<Boolean> original, @Local(argsOnly = true) float amount) {
         this.neobridge$damage.current().setNewDamage(amount);
         return DamageState.block(self, original.call(self, source)).getBlocked();
      }

      /** O jogo guarda a seguir a quantia como a que o escudo travou, e por isso ela passa a ser essa. */
      @WrapOperation(
         method = "hurtServer",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V")
      )
      private void neobridge$shieldWear(LivingEntity self, float amount, Operation<Void> original, @Local(argsOnly = true) LocalFloatRef damage) {
         if (this.neobridge$damage.block.shieldDamage() > 0.0F) {
            original.call(self, this.neobridge$damage.block.shieldDamage());
         }

         damage.set(this.neobridge$damage.block.getBlockedDamage());
      }

      @ModifyVariable(method = "hurtServer", at = @At(value = "STORE", ordinal = 1), argsOnly = true)
      private float neobridge$afterShield(float zero) {
         return this.neobridge$damage.current().getNewDamage();
      }

      @ModifyExpressionValue(method = "hurtServer", at = @At(value = "CONSTANT", args = "intValue=1", ordinal = 0))
      private int neobridge$fullyBlocked(int blocked) {
         return this.neobridge$damage.current().getNewDamage() <= 0.0F ? 1 : 0;
      }

      @Inject(
         method = "hurtServer",
         at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;invulnerableTime:I", ordinal = 0)
      )
      private void neobridge$settled(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
         this.neobridge$damage.current().setNewDamage(amount);
      }

      @WrapOperation(
         method = "hurtServer",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            ordinal = 0
         )
      )
      private void neobridge$whileInvulnerable(LivingEntity self, ServerLevel level, DamageSource source, float amount, Operation<Void> original) {
         this.neobridge$damage.current().setReduction(Reduction.INVULNERABILITY, this.lastHurt);
         original.call(self, level, source, amount);
      }

      @ModifyExpressionValue(method = "hurtServer", at = @At(value = "CONSTANT", args = "intValue=20", ordinal = 0))
      private int neobridge$invulnerability(int ticks) {
         int asked = this.neobridge$damage.current().getPostAttackInvulnerabilityTicks();
         return asked == 20 ? ticks : asked;
      }

      @Inject(
         method = "hurtServer",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;resolveMobResponsibleForDamage(Lnet/minecraft/world/damagesource/DamageSource;)V")
      )
      private void neobridge$taken(
         ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) LocalFloatRef damage
      ) {
         damage.set(this.neobridge$damage.current().getNewDamage());
      }

      @WrapMethod(method = "actuallyHurt")
      private void neobridge$apply(ServerLevel level, DamageSource source, float amount, Operation<Void> original) {
         DamageState.hurt((LivingEntity)(Object)this, source, amount, () -> original.call(level, source, amount));
      }

      @WrapOperation(
         method = "actuallyHurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F")
      )
      private float neobridge$armor(LivingEntity self, DamageSource source, float amount, Operation<Float> original) {
         return DamageState.armor(self, source, amount, original);
      }

      @WrapOperation(
         method = "actuallyHurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F")
      )
      private float neobridge$magic(LivingEntity self, DamageSource source, float amount, Operation<Float> original) {
         return DamageState.magic(self, source, original);
      }

      @WrapOperation(
         method = "actuallyHurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getAbsorptionAmount()F", ordinal = 0)
      )
      private float neobridge$absorbed(LivingEntity self, Operation<Float> original) {
         return this.neobridge$damage.current().getReduction(Reduction.ABSORPTION);
      }

      /** O jogo tira outra vez o dano a absorcao que sobra; sem mods nunca sobra nada, com um LivingDamageEvent sim. */
      @WrapOperation(
         method = "actuallyHurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V", ordinal = 1)
      )
      private void neobridge$absorbedOnce(LivingEntity self, float amount, Operation<Void> original) {
      }

      @ModifyVariable(method = "actuallyHurt", at = @At(value = "LOAD", ordinal = 6), argsOnly = true)
      private float neobridge$last(float amount, @Local(argsOnly = true) DamageSource source) {
         return DamageState.last((LivingEntity)(Object)this, source, amount);
      }

      @ModifyExpressionValue(
         method = "getDamageAfterMagicAbsorb",
         at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F", ordinal = 0)
      )
      private float neobridge$resistance(float after, DamageSource source, float before) {
         float reduced = before - after;
         if (reduced > 0.0F && reduced < 3.4028235E37F) {
            this.neobridge$damage.reduce(Reduction.MOB_EFFECTS, reduced);
         }

         return after;
      }

      @ModifyExpressionValue(
         method = "getDamageAfterMagicAbsorb",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterMagicAbsorb(FF)F")
      )
      private float neobridge$enchantments(float after) {
         DamageContainer container = this.neobridge$damage.current();
         if (container != null) {
            container.setReduction(Reduction.ENCHANTMENTS, container.getNewDamage() - after);
         }

         return after;
      }

      @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
      private void neobridge$magicResult(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
         this.neobridge$damage.magic = cir.getReturnValueF();
      }

      /** Um escudo e o que diz que trava (ItemAbilities.SHIELD_BLOCK), nao so um ShieldItem. */
      @ModifyExpressionValue(
         method = "isDamageSourceBlocked",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;")
      )
      private Item neobridge$isShield(Item item, @Local ItemStack stack) {
         return ((IItemStackExtension)(Object)stack).canPerformAction(ItemAbilities.SHIELD_BLOCK) ? Items.SHIELD : Items.AIR;
      }
   }

   @Mixin(Player.class)
   public abstract static class Players {
      @WrapMethod(method = "actuallyHurt")
      private void neobridge$apply(ServerLevel level, DamageSource source, float amount, Operation<Void> original) {
         DamageState.hurt((LivingEntity)(Object)this, source, amount, () -> original.call(level, source, amount));
      }

      @WrapOperation(
         method = "actuallyHurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F")
      )
      private float neobridge$armor(Player self, DamageSource source, float amount, Operation<Float> original) {
         return DamageState.armor(self, source, amount, original);
      }

      @WrapOperation(
         method = "actuallyHurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F")
      )
      private float neobridge$magic(Player self, DamageSource source, float amount, Operation<Float> original) {
         return DamageState.magic(self, source, original);
      }

      @WrapOperation(
         method = "actuallyHurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAbsorptionAmount()F", ordinal = 0)
      )
      private float neobridge$absorbed(Player self, Operation<Float> original) {
         return DamageState.of(self).current().getReduction(Reduction.ABSORPTION);
      }

      @ModifyVariable(method = "actuallyHurt", at = @At(value = "LOAD", ordinal = 6), argsOnly = true)
      private float neobridge$last(float amount, @Local(argsOnly = true) DamageSource source) {
         return DamageState.last((LivingEntity)(Object)this, source, amount);
      }

      @WrapOperation(
         method = "hurtCurrentlyUsedShield",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
      )
      private boolean neobridge$isShield(ItemStack stack, Item shield, Operation<Boolean> original) {
         return ((IItemStackExtension)(Object)stack).canPerformAction(ItemAbilities.SHIELD_BLOCK);
      }
   }
}
