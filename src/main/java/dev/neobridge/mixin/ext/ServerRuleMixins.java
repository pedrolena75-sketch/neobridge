package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.NeoBridge;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.EnchantCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.neoforged.neoforge.common.NeoForgeConfig;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Pequenas mudancas do NeoForge a comandos, premios e entidades que dao erro. */
public final class ServerRuleMixins {
   private ServerRuleMixins() {
   }

   @Mixin(EnchantCommand.class)
   public abstract static class Enchant {
      @WrapOperation(method = "enchant", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;canEnchant(Lnet/minecraft/world/item/ItemStack;)Z"))
      private static boolean neobridge$supports(
         Enchantment enchantment, ItemStack stack, Operation<Boolean> original, @Local(argsOnly = true) Holder<Enchantment> holder
      ) {
         return ((IItemStackExtension)(Object)stack).supportsEnchantment(holder);
      }
   }

   @Mixin(AdvancementRewards.class)
   public abstract static class Luck {
      @WrapOperation(
         method = "grant",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootParams$Builder;create(Lnet/minecraft/util/context/ContextKeySet;)Lnet/minecraft/world/level/storage/loot/LootParams;")
      )
      private LootParams neobridge$luck(LootParams.Builder params, ContextKeySet keys, Operation<LootParams> original, @Local(argsOnly = true) ServerPlayer player) {
         return original.call(params.withLuck(player.getLuck()), keys);
      }
   }

   /** As sugestoes dos comandos acham os ids dos mods so pelo nome, sem ser preciso escrever o mod primeiro. */
   @Mixin(SharedSuggestionProvider.class)
   public interface Suggestions {
      @ModifyExpressionValue(
         method = "filterResources(Ljava/lang/Iterable;Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Consumer;)V",
         at = @At(value = "INVOKE", target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z")
      )
      private static boolean neobridge$anyMod(boolean vanilla) {
         return true;
      }
   }

   /** O FinalizeSpawnEvent cancelou este bicho enquanto o mundo era gerado. */
   @Mixin(WorldGenRegion.class)
   public abstract static class Generation {
      @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
      private void neobridge$cancelled(Entity entity, CallbackInfoReturnable<Boolean> cir) {
         if (entity.isRemoved()) {
            cir.setReturnValue(false);
         }
      }
   }

   /** removeErroringEntities, do neoforge-server.toml. */
   @Mixin(Level.class)
   public abstract static class EntityErrors {
      @WrapMethod(method = "guardEntityTick")
      private <T extends Entity> void neobridge$guard(Consumer<T> tick, T entity, Operation<Void> original) {
         try {
            original.call(tick, entity);
         } catch (ReportedException e) {
            if (!NeoForgeConfig.SERVER.removeErroringEntities.get()) {
               throw e;
            }

            NeoBridge.LOG.error("{}", e.getReport().getFriendlyReport(ReportType.CRASH));
            entity.discard();
         }
      }
   }

   /** removeErroringBlockEntities, do neoforge-server.toml. */
   @Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity")
   public abstract static class BlockEntityErrors {
      @Shadow
      @Final
      private BlockEntity blockEntity;

      @WrapMethod(method = "tick")
      private void neobridge$guard(Operation<Void> original) {
         try {
            original.call();
         } catch (ReportedException e) {
            if (!NeoForgeConfig.SERVER.removeErroringBlockEntities.get()) {
               throw e;
            }

            NeoBridge.LOG.error("{}", e.getReport().getFriendlyReport(ReportType.CRASH));
            this.blockEntity.setRemoved();
            this.blockEntity.getLevel().removeBlockEntity(this.blockEntity.getBlockPos());
         }
      }
   }

   @Mixin(ResourceKey.class)
   public abstract static class Key implements Comparable<ResourceKey<?>> {
      @Override
      public int compareTo(ResourceKey<?> other) {
         ResourceKey<?> self = (ResourceKey<?>)(Object)this;
         int registry = self.registry().compareTo(other.registry());
         return registry != 0 ? registry : self.location().compareTo(other.location());
      }
   }

   @Mixin(FileToIdConverter.class)
   public abstract static class Files {
      @Shadow
      @Final
      private String prefix;
      @Shadow
      @Final
      private String extension;

      public Map<ResourceLocation, Resource> listMatchingResourcesFromNamespace(ResourceManager manager, String namespace) {
         return manager.listResources(this.prefix, path -> path.getNamespace().equals(namespace) && path.getPath().endsWith(this.extension));
      }

      public Map<ResourceLocation, List<Resource>> listMatchingResourceStacksFromNamespace(ResourceManager manager, String namespace) {
         return manager.listResourceStacks(this.prefix, path -> path.getNamespace().equals(namespace) && path.getPath().endsWith(this.extension));
      }
   }
}
