package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.compat.AttributeTooltips;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** require = 0: ha mods que trocam estas linhas pelas deles. */
@Mixin(ItemStack.class)
public abstract class AttributeTooltipMixin implements AttributeTooltips.Lines {
   @Shadow
   private void addAttributeTooltips(Consumer<Component> tooltip, Player player) {
   }

   @Override
   public void neobridge$attributeLines(Consumer<Component> tooltip, Player player) {
      this.addAttributeTooltips(tooltip, player);
   }

   @WrapOperation(
      method = "getTooltipLines",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addAttributeTooltips(Ljava/util/function/Consumer;Lnet/minecraft/world/entity/player/Player;)V"),
      require = 0
   )
   private void neobridge$attributes(
      ItemStack self, Consumer<Component> tooltip, Player player, Operation<Void> original,
      @Local(argsOnly = true) Item.TooltipContext context, @Local(argsOnly = true) TooltipFlag flag
   ) {
      AttributeTooltips.write(self, tooltip, AttributeTooltipContext.of(player, context, flag), () -> original.call(self, tooltip, player));
   }

   @WrapOperation(
      method = "addAttributeTooltips",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V"),
      require = 0
   )
   private void neobridge$skip(ItemStack self, EquipmentSlotGroup group, BiConsumer<Holder<Attribute>, AttributeModifier> lines, Operation<Void> original) {
      BiConsumer<Holder<Attribute>, AttributeModifier> kept = AttributeTooltips.filter(group, lines);
      if (kept != null) {
         original.call(self, group, kept);
      }
   }
}
