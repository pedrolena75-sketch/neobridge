package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Dynamic;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A lista de mods gravada no mundo, as estruturas dos mods em mundos antigos e quem pode usar @a nos comandos. */
public final class WorldFileMixins {
   private WorldFileMixins() {
   }

   @Mixin(LevelStorageSource.class)
   public interface Reader {
      @org.spongepowered.asm.mixin.gen.Invoker("readLightweightData")
      static Tag neobridge$read(Path path) {
         throw new AssertionError();
      }
   }

   @Mixin(LevelStorageSource.LevelStorageAccess.class)
   public abstract static class Access {
      @Shadow
      @Final
      LevelStorageSource.LevelDirectory levelDirectory;
      @Unique
      private boolean neobridge$modsRead;

      @ModifyVariable(method = "saveLevelData", at = @At("HEAD"), argsOnly = true)
      private CompoundTag neobridge$writeMods(CompoundTag tag) {
         CommonHooks.writeAdditionalLevelSaveData(tag);
         return tag;
      }

      @Inject(method = "getDataTag(Z)Lcom/mojang/serialization/Dynamic;", at = @At("RETURN"))
      private void neobridge$readMods(boolean fallback, CallbackInfoReturnable<Dynamic<?>> cir) {
         if (!this.neobridge$modsRead) {
            this.neobridge$modsRead = true;
            try {
               if (Reader.neobridge$read(fallback ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile()) instanceof CompoundTag tag) {
                  CommonHooks.readAdditionalLevelSaveData(tag, this.levelDirectory);
               }
            } catch (Exception e) {
               dev.neobridge.NeoBridge.LOG.error("A lista de mods do mundo nao se leu", e);
            }
         }
      }
   }

   @Mixin(StructuresBecomeConfiguredFix.class)
   public abstract static class Structures {
      @ModifyExpressionValue(
         method = "findUpdatedStructureType",
         at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0)
      )
      private Object neobridge$modded(Object known, @Local String id) {
         return known != null ? known : CommonHooks.getStructureConversion(id);
      }

      /** Uma estrutura de um mod passa como esta; uma desconhecida leva um prefixo, para o jogo a saltar com um aviso. */
      @ModifyReturnValue(method = "findUpdatedStructureType", at = @At(value = "RETURN", ordinal = 0))
      private Dynamic<?> neobridge$unknown(Dynamic<?> none, @Local(argsOnly = true, ordinal = 0) Dynamic<?> name, @Local(argsOnly = true, ordinal = 1) Dynamic<?> out) {
         String id = name.asString("UNKNOWN").toLowerCase(Locale.ROOT);
         return out.createString(CommonHooks.checkStructureNamespace(id) ? id : "unknown." + id);
      }
   }

   @Mixin(EntitySelectorParser.class)
   public abstract static class SelectorParser {
      @ModifyReturnValue(method = "allowSelectors", at = @At("RETURN"))
      private static boolean neobridge$allowed(boolean allowed, Object source) {
         return allowed || CommonHooks.neobridge$selectorPermission(source);
      }
   }

   @Mixin(EntitySelector.class)
   public abstract static class Selector {
      @ModifyExpressionValue(
         method = "checkPermissions",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/commands/CommandSourceStack;hasPermission(I)Z")
      )
      private boolean neobridge$allowed(boolean allowed, CommandSourceStack source) {
         return allowed || CommonHooks.neobridge$selectorPermission(source);
      }
   }
}
