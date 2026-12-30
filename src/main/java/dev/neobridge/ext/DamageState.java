package dev.neobridge.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.BridgeEventBus;
import java.util.Stack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction;
import net.neoforged.neoforge.common.extensions.ILivingEntityExtension;
import net.neoforged.neoforge.event.entity.living.ForgeLivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHurtEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

/**
 * O dano a meio de ser aplicado a uma entidade, como no NeoForge: um so contentor atravessa o escudo, a armadura, os
 * encantamentos e a absorcao, e os mods mexem nele em cada passo. Os mixins (DamageMixins) so chamam isto no sitio certo.
 */
public final class DamageState {
   /** Uma pilha: magoar uma entidade pode, a meio, magoa-la outra vez. */
   public final Stack<DamageContainer> containers = new Stack<>();
   public LivingShieldBlockEvent block;
   /** O que o getDamageAfterMagicAbsorb da LivingEntity devolveu, para se notar o que uma subclasse (a bruxa) lhe tirou depois. */
   public float magic;
   private float passed;
   private boolean applied;

   public interface Holder {
      DamageState neobridge$damage();
   }

   public static DamageState of(LivingEntity entity) {
      return ((Holder)entity).neobridge$damage();
   }

   /** O contentor em curso, ou null se alguem chamou uma parte do calculo por fora de um dano. */
   public DamageContainer current() {
      return this.containers.isEmpty() ? null : this.containers.peek();
   }

   public void reduce(Reduction reduction, float amount) {
      if (!this.containers.isEmpty()) {
         this.containers.peek().setReduction(reduction, amount);
      }
   }

   /** O actuallyHurt por inteiro. Quem o chamar diretamente (um mod) ganha um contentor so para isso. */
   public static void hurt(LivingEntity entity, DamageSource source, float amount, Runnable original) {
      DamageState state = of(entity);
      boolean own = state.containers.isEmpty();
      if (own) {
         state.containers.push(new DamageContainer(source, amount));
      }

      DamageContainer container = state.current();
      float passedBefore = state.passed;
      boolean appliedBefore = state.applied;
      state.passed = amount;
      state.applied = false;
      try {
         original.run();
         if (state.applied) {
            if (container.getNewDamage() != 0.0F) {
               ((ILivingEntityExtension)entity).onDamageTaken(container);
            }

            if (BridgeEventBus.heard(LivingDamageEvent.Post.class)) {
               NeoForge.EVENT_BUS.post(new LivingDamageEvent.Post(entity, container));
            }
         }
      } finally {
         state.passed = passedBefore;
         state.applied = appliedBefore;
         if (own) {
            state.containers.pop();
         }
      }
   }

   public static float armor(LivingEntity entity, DamageSource source, float amount, Operation<Float> original) {
      DamageState state = of(entity);
      DamageContainer container = state.current();
      state.applied = true;
      // um mod Fabric mudou a quantia a entrada do actuallyHurt
      if (amount != state.passed) {
         container.setNewDamage(amount);
      }

      if (BridgeEventBus.heard(LivingHurtEvent.class)) {
         LivingHurtEvent event = NeoForge.EVENT_BUS.post(new LivingHurtEvent(entity, source, container.getNewDamage()));
         container.setNewDamage(event.isCanceled() ? 0.0F : Math.max(0.0F, event.getAmount()));
      }

      float before = container.getNewDamage();
      container.setReduction(Reduction.ARMOR, before - original.call(entity, source, before));
      return container.getNewDamage();
   }

   public static float magic(LivingEntity entity, DamageSource source, Operation<Float> original) {
      DamageState state = of(entity);
      DamageContainer container = state.current();
      state.magic = Float.NaN;
      float after = original.call(entity, source, container.getNewDamage());
      if (after != state.magic) {
         container.setNewDamage(Float.isNaN(state.magic) ? after : container.getNewDamage() + after - state.magic);
      }

      float damage = BridgeEventBus.heard(LivingDamageEvent.Pre.class)
         ? NeoForge.EVENT_BUS.post(new LivingDamageEvent.Pre(entity, container)).getNewDamage()
         : container.getNewDamage();
      container.setReduction(Reduction.ABSORPTION, Math.min(entity.getAbsorptionAmount(), damage));
      return damage;
   }

   /** O LivingDamageEvent do Forge, que vem depois da absorcao e so mexe no que vai a vida. */
   public static float last(LivingEntity entity, DamageSource source, float amount) {
      if (!BridgeEventBus.heard(ForgeLivingDamageEvent.class)) {
         return amount;
      }

      ForgeLivingDamageEvent event = NeoForge.EVENT_BUS.post(new ForgeLivingDamageEvent(entity, source, amount));
      float left = event.isCanceled() ? 0.0F : event.getAmount();
      of(entity).current().setNewDamage(left);
      return left;
   }

   public static LivingShieldBlockEvent block(LivingEntity entity, boolean blocked) {
      DamageState state = of(entity);
      state.block = CommonHooks.onDamageBlock(entity, state.current(), blocked);
      state.current().setBlockedDamage(state.block);
      return state.block;
   }
}
