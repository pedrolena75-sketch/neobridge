package dev.neobridge.mixin.ext;

import java.util.UUID;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
   @Shadow
   private UUID target;

   public UUID getTarget() {
      return this.target;
   }
}
