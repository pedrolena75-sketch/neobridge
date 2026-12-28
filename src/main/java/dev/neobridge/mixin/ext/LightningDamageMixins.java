package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.ext.LightningDamage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** O NeoForge deixa mudar o dano de um raio (LightningBolt.setDamage); no vanilla sao sempre 5. */
public final class LightningDamageMixins {
   private LightningDamageMixins() {
   }

   @Mixin(LightningBolt.class)
   public abstract static class Bolt implements LightningDamage {
      @Unique
      private float neobridge$damage = 5.0F;

      @Override
      public void setDamage(float damage) {
         this.neobridge$damage = damage;
      }

      @Override
      public float getDamage() {
         return this.neobridge$damage;
      }
   }

   @Mixin(Entity.class)
   public abstract static class Struck {
      @ModifyConstant(method = "thunderHit", constant = @Constant(floatValue = 5.0F))
      private float neobridge$damage(float vanilla, @Local(argsOnly = true) LightningBolt bolt) {
         return ((LightningDamage)bolt).getDamage();
      }
   }
}
