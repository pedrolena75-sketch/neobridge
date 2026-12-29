package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Metodos que o NeoForge acrescenta a classes do jogo; sem eles o mod que os chama rebenta. */
public final class AddedMemberMixins {
   private AddedMemberMixins() {
   }

   @Mixin(ServerPlayer.class)
   public abstract static class TabList {
      @Shadow
      private String language;
      @Shadow
      public ServerGamePacketListenerImpl connection;
      @Unique private Component neobridge$header = Component.empty();
      @Unique private Component neobridge$footer = Component.empty();

      public String getLanguage() {
         return this.language;
      }

      public Component getTabListHeader() {
         return this.neobridge$header;
      }

      public void setTabListHeader(Component header) {
         this.setTabListHeaderFooter(header, this.neobridge$footer);
      }

      public Component getTabListFooter() {
         return this.neobridge$footer;
      }

      public void setTabListFooter(Component footer) {
         this.setTabListHeaderFooter(this.neobridge$header, footer);
      }

      public void setTabListHeaderFooter(Component header, Component footer) {
         if (!Objects.equals(header, this.neobridge$header) || !Objects.equals(footer, this.neobridge$footer)) {
            this.neobridge$header = Objects.requireNonNull(header, "header");
            this.neobridge$footer = Objects.requireNonNull(footer, "footer");
            this.connection.send(new ClientboundTabListPacket(header, footer));
         }
      }
   }

   @Mixin(Player.class)
   public abstract static class NameParts {
      @Unique
      private final List<MutableComponent> neobridge$prefixes = new ArrayList<>();
      @Unique
      private final List<MutableComponent> neobridge$suffixes = new ArrayList<>();

      public Collection<MutableComponent> getPrefixes() {
         return this.neobridge$prefixes;
      }

      public Collection<MutableComponent> getSuffixes() {
         return this.neobridge$suffixes;
      }

      @ModifyExpressionValue(
         method = "getDisplayName",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/scores/PlayerTeam;formatNameForTeam(Lnet/minecraft/world/scores/Team;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;")
      )
      private MutableComponent neobridge$parts(MutableComponent name) {
         if (this.neobridge$prefixes.isEmpty() && this.neobridge$suffixes.isEmpty()) {
            return name;
         }

         MutableComponent whole = Component.literal("");
         this.neobridge$prefixes.forEach(whole::append);
         whole.append(name);
         this.neobridge$suffixes.forEach(whole::append);
         return whole;
      }
   }

   @Mixin(AnvilMenu.class)
   public abstract static class Anvil {
      @Shadow
      @Final
      private DataSlot cost;

      public void setMaximumCost(long value) {
         this.cost.set((int)Mth.clamp(value, 0L, Integer.MAX_VALUE));
      }
   }

   @Mixin(DyeColor.class)
   public abstract static class Dyes {
      public TagKey<Item> getDyedTag() {
         return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dyed/" + ((DyeColor)(Object)this).getName()));
      }
   }

   @Mixin(BlockEntityType.class)
   public abstract static class ValidBlocks {
      @Shadow
      @Final
      private Set<Block> validBlocks;

      public Set<Block> getValidBlocks() {
         return java.util.Collections.unmodifiableSet(this.validBlocks);
      }
   }

   @Mixin(MinecraftServer.class)
   public abstract static class Worlds {
      @Shadow
      @Final
      private Map<ResourceKey<Level>, ServerLevel> levels;

      public synchronized Map<ResourceKey<Level>, ServerLevel> forgeGetWorldMap() {
         return this.levels;
      }

      /** O jogo percorre os mundos sem copia guardada: nao ha nada a refazer. */
      public synchronized void markWorldsDirty() {
      }
   }

   @Mixin(HopperBlockEntity.class)
   public abstract static class Hoppers {
      @Shadow
      private long tickedGameTime;

      public long getLastUpdateTime() {
         return this.tickedGameTime;
      }
   }

   @Mixin(ConnectionProtocol.class)
   public abstract static class Protocols {
      public boolean isPlay() {
         return (Object)this == ConnectionProtocol.PLAY;
      }

      public boolean isConfiguration() {
         return (Object)this == ConnectionProtocol.CONFIGURATION;
      }
   }

   @Mixin(PersistentEntitySectionManager.class)
   public abstract static class Sections<T extends EntityAccess> {
      @Shadow
      protected abstract boolean addEntity(T entity, boolean loaded);

      // shortcut: o EntityJoinLevelEvent sai na mesma; separar se um mod se queixar de o receber duas vezes
      public boolean addNewEntityWithoutEvent(T entity) {
         return this.addEntity(entity, false);
      }
   }

   @Mixin(MapItem.class)
   public abstract static class Maps {
      @Inject(method = "getSavedData(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;", at = @At("HEAD"), cancellable = true)
      private static void neobridge$custom(ItemStack stack, Level level, CallbackInfoReturnable<MapItemSavedData> cir) {
         cir.setReturnValue(stack.getItem() instanceof MapItem map ? ((Maps)(Object)map).getCustomMapData(stack, level) : null);
      }

      protected MapItemSavedData getCustomMapData(ItemStack stack, Level level) {
         return MapItem.getSavedData(stack.get(DataComponents.MAP_ID), level);
      }
   }

   @Mixin(PlayerDataStorage.class)
   public abstract static class PlayerFiles {
      @Shadow
      @Final
      private File playerDir;

      public File getPlayerDir() {
         return this.playerDir;
      }
   }

   @Mixin(PatchedDataComponentMap.class)
   public abstract static class Patches {
      @Shadow
      private it.unimi.dsi.fastutil.objects.Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch;

      public boolean isPatchEmpty() {
         return this.patch.isEmpty();
      }
   }

   @Mixin(Slime.class)
   public abstract static class SlimeParticles {
      protected boolean spawnCustomParticles() {
         return false;
      }

      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
      private void neobridge$particles(Level level, ParticleOptions particle, double x, double y, double z, double dx, double dy, double dz, Operation<Void> original) {
         if (!this.spawnCustomParticles()) {
            original.call(level, particle, x, y, z, dx, dy, dz);
         }
      }
   }

   @Mixin(EntityType.Builder.class)
   public abstract static class TypeBuilder<T extends Entity> {
      @Unique
      private boolean neobridge$onlyOp;

      public EntityType.Builder<T> setOnlyOpCanSetNbt(boolean onlyOp) {
         this.neobridge$onlyOp = onlyOp;
         return (EntityType.Builder<T>)(Object)this;
      }

      @ModifyReturnValue(method = "build", at = @At("RETURN"))
      private EntityType<T> neobridge$onlyOp(EntityType<T> type) {
         if (this.neobridge$onlyOp) {
            dev.neobridge.ext.OnlyOpTypes.TYPES.add(type);
         }

         return type;
      }
   }

   @Mixin(EntityType.class)
   public abstract static class Types {
      @ModifyReturnValue(method = "onlyOpCanSetNbt", at = @At("RETURN"))
      private boolean neobridge$onlyOp(boolean onlyOp) {
         return onlyOp || dev.neobridge.ext.OnlyOpTypes.TYPES.contains((EntityType<?>)(Object)this);
      }
   }
}
