package dev.neobridge.mixin.ext;

import dev.neobridge.compat.VanillaStatics;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.Tool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// SwordItem(Tier, Properties, Tool) do NeoForge: o construtor vanilla poria o Tool padrao por cima do do mod
@Mixin(SwordItem.class)
public abstract class SwordItemMixin {
   @ModifyArg(
      method = "<init>(Lnet/minecraft/world/item/Tier;Lnet/minecraft/world/item/Item$Properties;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item$Properties;component(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Lnet/minecraft/world/item/Item$Properties;"),
      index = 1,
      require = 0
   )
   private static Object neobridge$customTool(Object value) {
      Tool custom = VanillaStatics.takePendingTool();
      return custom != null ? custom : value;
   }
}
