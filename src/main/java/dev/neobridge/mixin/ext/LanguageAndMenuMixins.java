package dev.neobridge.mixin.ext;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.compat.RichLanguage;
import dev.neobridge.ext.MenuBridge;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.locale.Language;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.util.InsertingContents;
import net.neoforged.neoforge.network.IContainerFactory;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Traducoes ricas do NeoForge e menus com dados extra. */
public final class LanguageAndMenuMixins {
   private LanguageAndMenuMixins() {
   }

   @Mixin(Language.class)
   public abstract static class Texts implements RichLanguage {
      @Unique
      private Map<String, Component> neobridge$rich = Map.of();

      @WrapOperation(
         method = "loadFromJson",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/util/GsonHelper;convertToString(Lcom/google/gson/JsonElement;Ljava/lang/String;)Ljava/lang/String;")
      )
      private static String neobridge$richText(JsonElement json, String key, Operation<String> original) {
         return json.isJsonArray() || json.isJsonObject() ? RichLanguage.read(json, key) : original.call(json, key);
      }

      @Override
      public void neobridge$components(Map<String, Component> components) {
         this.neobridge$rich = components;
      }

      @Override
      public Component getComponent(String key) {
         return this.neobridge$rich.get(key);
      }

      public Map<String, String> getLanguageData() {
         return Map.of();
      }
   }

   @Mixin(TranslatableContents.class)
   public abstract static class Contents {
      @Shadow
      @Final
      private String key;
      @Shadow
      private List<FormattedText> decomposedParts;

      @Inject(
         method = "decompose",
         at = @At(value = "FIELD", target = "Lnet/minecraft/network/chat/contents/TranslatableContents;decomposedWith:Lnet/minecraft/locale/Language;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER),
         cancellable = true
      )
      private void neobridge$rich(CallbackInfo ci) {
         Component rich = ((RichLanguage)Language.getInstance()).getComponent(this.key);
         if (rich != null) {
            this.decomposedParts = ImmutableList.of(rich);
            ci.cancel();
         }
      }

      @WrapMethod(method = "visit(Lnet/minecraft/network/chat/FormattedText$StyledContentConsumer;Lnet/minecraft/network/chat/Style;)Ljava/util/Optional;")
      private Optional<?> neobridge$arguments(FormattedText.StyledContentConsumer<?> visitor, Style style, Operation<Optional<?>> original) {
         if (!InsertingContents.pushTranslation((TranslatableContents)(Object)this)) {
            return Optional.empty();
         }

         try {
            return original.call(visitor, style);
         } finally {
            InsertingContents.popTranslation();
         }
      }

      @WrapMethod(method = "visit(Lnet/minecraft/network/chat/FormattedText$ContentConsumer;)Ljava/util/Optional;")
      private Optional<?> neobridge$arguments(FormattedText.ContentConsumer<?> visitor, Operation<Optional<?>> original) {
         if (!InsertingContents.pushTranslation((TranslatableContents)(Object)this)) {
            return Optional.empty();
         }

         try {
            return original.call(visitor);
         } finally {
            InsertingContents.popTranslation();
         }
      }
   }

   @Mixin(ComponentSerialization.class)
   public abstract static class ContentTypes {
      @ModifyArg(
         method = "createCodec",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/ComponentSerialization;createLegacyComponentMatcher([Lnet/minecraft/util/StringRepresentable;Ljava/util/function/Function;Ljava/util/function/Function;Ljava/lang/String;)Lcom/mojang/serialization/MapCodec;"),
         index = 0
      )
      private static StringRepresentable[] neobridge$inserting(StringRepresentable[] types) {
         StringRepresentable[] all = Arrays.copyOf(types, types.length + 1);
         all[types.length] = InsertingContents.TYPE;
         return all;
      }
   }

   @Mixin(MenuType.class)
   public abstract static class MenuData {
      @WrapOperation(
         method = "create",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/MenuType$MenuSupplier;create(ILnet/minecraft/world/entity/player/Inventory;)Lnet/minecraft/world/inventory/AbstractContainerMenu;")
      )
      private AbstractContainerMenu neobridge$withData(MenuType.MenuSupplier<?> supplier, int id, Inventory inventory, Operation<AbstractContainerMenu> original) {
         RegistryFriendlyByteBuf data = supplier instanceof IContainerFactory<?> ? MenuBridge.takeData(inventory) : null;
         return data != null ? ((IContainerFactory<?>)supplier).create(id, inventory, data) : original.call(supplier, id, inventory);
      }
   }
}
