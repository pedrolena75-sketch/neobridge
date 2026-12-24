package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({LivingEntity.class})
public abstract class LivingEntityDamageMixin {
   /**
    * O 1.21.2 partiu o hurt em dois: o Entity.hurt(DamageSource, float) passou a final e o trabalho mudou-se para o
    * hurtServer(ServerLevel, DamageSource, float) e o hurtClient(DamageSource). Por isso o alvo "hurt" deixou de
    * existir no LivingEntity -- era esse o "Multi-target reference conflict" com lista de alvos vazia.
    *
    * <p>O hurtServer e exatamente o caminho que este gancho ja queria: o evento so era posto do lado do servidor, e
    * a verificacao isClientSide() que isso obrigava deixa de ser precisa, porque aqui o nivel ja e um ServerLevel.
    */
   @WrapMethod(
      method = {"hurtServer"}
   )
   private boolean neobridge$incomingDamage(ServerLevel level, DamageSource source, float amount, Operation<Boolean> original) {
      LivingEntity self = (LivingEntity)(Object)this;
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(LivingIncomingDamageEvent.class)) {
         LivingIncomingDamageEvent event = bus.post(new LivingIncomingDamageEvent(self, new DamageContainer(source, amount)));
         return event.isCanceled() ? false : (Boolean)original.call(new Object[]{level, source, event.getAmount()});
      } else {
         return (Boolean)original.call(new Object[]{level, source, amount});
      }
   }
}
