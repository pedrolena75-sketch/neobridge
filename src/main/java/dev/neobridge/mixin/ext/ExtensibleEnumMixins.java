package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.compat.DisplayContextExt;
import dev.neobridge.compat.RarityExt;
import dev.neobridge.loader.EnumExtender;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DeathMessageType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Os enums que o NeoForge deixa os mods aumentar. Quem junta as constantes e o EnumExtender, antes de estes entrarem. */
public final class ExtensibleEnumMixins {
   private ExtensibleEnumMixins() {
   }

   @Mixin({
      DamageEffects.class, DamageScaling.class, DeathMessageType.class, MobCategory.class, RecipeBookType.class, ItemUseAnimation.class,
      FireworkExplosion.Shape.class, BiomeSpecialEffects.GrassColorModifier.class
   })
   public abstract static class Plain implements IExtensibleEnum {
   }

   @Mixin(ItemDisplayContext.class)
   public abstract static class Display implements IExtensibleEnum, DisplayContextExt {
      public boolean isModded() {
         return dev.neobridge.loader.EnumExtender.isAdded(this);
      }

   }

   @Mixin(Rarity.class)
   public abstract static class Rarities implements IExtensibleEnum, RarityExt {
   }

   @Mixin(ItemStack.class)
   public abstract static class Names {
      @WrapOperation(
         method = {"getStyledHoverName", "getDisplayName"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/MutableComponent;withStyle(Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;")
      )
      private MutableComponent neobridge$rarityStyle(MutableComponent name, ChatFormatting format, Operation<MutableComponent> original) {
         Rarity rarity = ((ItemStack)(Object)this).getRarity();
         return EnumExtender.isAdded(rarity) && format == rarity.color()
            ? name.withStyle(((RarityExt)(Object)rarity).getStyleModifier())
            : original.call(name, format);
      }
   }
}
