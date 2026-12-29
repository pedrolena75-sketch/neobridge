package dev.neobridge.mixin.ext;

import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.DeadBushBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WebBlock;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.common.extensions.IAbstractBoatExtension;
import net.neoforged.neoforge.common.extensions.IAdvancementBuilderExtension;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;
import net.neoforged.neoforge.common.extensions.IBlockAndTintGetterExtension;
import net.neoforged.neoforge.common.extensions.IBlockGetterExtension;
import net.neoforged.neoforge.common.extensions.IBucketPickupExtension;
import net.neoforged.neoforge.common.extensions.IClientCommonPacketListenerExtension;
import net.neoforged.neoforge.common.extensions.ICommandSourceStackExtension;
import net.neoforged.neoforge.common.extensions.IDataComponentHolderExtension;
import net.neoforged.neoforge.common.extensions.IDataComponentMapBuilderExtensions;
import net.neoforged.neoforge.common.extensions.IDispensibleContainerItemExtension;
import net.neoforged.neoforge.common.extensions.IFallableExtension;
import net.neoforged.neoforge.common.extensions.IFriendlyByteBufExtension;
import net.neoforged.neoforge.common.extensions.IHolderExtension;
import net.neoforged.neoforge.common.extensions.IHolderLookupProviderExtension;
import net.neoforged.neoforge.common.extensions.IHolderSetExtension;
import net.neoforged.neoforge.common.extensions.IItemPropertiesExtensions;
import net.neoforged.neoforge.common.extensions.ILevelReaderExtension;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.extensions.IMobEffectExtension;
import net.neoforged.neoforge.common.extensions.IPackResourcesExtension;
import net.neoforged.neoforge.common.extensions.IPlayerListExtension;
import net.neoforged.neoforge.common.extensions.IServerChunkCacheExtension;
import net.neoforged.neoforge.common.extensions.IServerCommonPacketListenerExtension;
import net.neoforged.neoforge.common.extensions.IServerConfigurationPacketListenerExtension;
import net.neoforged.neoforge.common.extensions.IServerGamePacketListenerExtension;
import net.neoforged.neoforge.common.extensions.TooltipFlagExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Liga as interfaces de extensao do NeoForge as classes do jogo (injected-interfaces.json do NeoForge). Sem isto os
 * mods que as usam pelo nome davam IncompatibleClassChangeError, e as chamadas aos metodos delas caiam no valor seguro.
 */
public final class InterfaceMixins {
   private InterfaceMixins() {
   }

   @Mixin(Advancement.Builder.class)
   public abstract static class $AdvancementBuilder implements IAdvancementBuilderExtension {
   }

   @Mixin(CommandSourceStack.class)
   public abstract static class $CommandSourceStack implements ICommandSourceStackExtension {
   }

   @Mixin(Holder.class)
   public interface $Holder<T> extends IHolderExtension<T> {
   }

   @Mixin(HolderLookup.Provider.class)
   public interface $HolderLookupProvider extends IHolderLookupProviderExtension {
   }

   @Mixin(HolderSet.class)
   public interface $HolderSet<T> extends IHolderSetExtension<T> {
   }

   @Mixin(DataComponentHolder.class)
   public interface $DataComponentHolder extends IDataComponentHolderExtension {
   }

   @Mixin(DataComponentMap.Builder.class)
   public abstract static class $DataComponentMapBuilder implements IDataComponentMapBuilderExtensions {
   }

   @Mixin(FriendlyByteBuf.class)
   public abstract static class $FriendlyByteBuf implements IFriendlyByteBufExtension {
   }

   @Mixin(ClientCommonPacketListener.class)
   public interface $ClientCommonPacketListener extends IClientCommonPacketListenerExtension {
   }

   @Mixin(ServerCommonPacketListener.class)
   public interface $ServerCommonPacketListener extends IServerCommonPacketListenerExtension {
   }

   @Mixin(ServerConfigurationPacketListener.class)
   public interface $ServerConfigurationPacketListener extends IServerConfigurationPacketListenerExtension {
   }

   @Mixin(ServerGamePacketListener.class)
   public interface $ServerGamePacketListener extends IServerGamePacketListenerExtension {
   }

   @Mixin(ServerChunkCache.class)
   public abstract static class $ServerChunkCache implements IServerChunkCacheExtension {
   }

   @Mixin(PackResources.class)
   public interface $PackResources extends IPackResourcesExtension {
   }

   @Mixin(PlayerList.class)
   public abstract static class $PlayerList implements IPlayerListExtension {
   }

   @Mixin(MobEffect.class)
   public abstract static class $MobEffect implements IMobEffectExtension {
   }

   @Mixin(Shearable.class)
   public interface $Shearable extends IShearable {
   }

   @Mixin(Attribute.class)
   public abstract static class $Attribute implements IAttributeExtension {
      @Shadow
      private Attribute.Sentiment sentiment;

      /** Cores do NeoForge para as linhas de atributos juntas (Attribute.java.patch). */
      public TextColor getMergedStyle(boolean isPositive) {
         return TextColor.fromRgb(switch (this.sentiment) {
            case POSITIVE -> isPositive ? 0x7A7AF9 : 0xF93131;
            case NEGATIVE -> isPositive ? 0xF93131 : 0x7A7AF9;
            case NEUTRAL -> 0xCCCCCC;
         });
      }
   }

   @Mixin(AbstractBoat.class)
   public abstract static class $AbstractBoat implements IAbstractBoatExtension {
   }

   @Mixin(MenuType.class)
   public abstract static class $MenuType<T> implements IMenuTypeExtension<T> {
   }

   @Mixin(DispensibleContainerItem.class)
   public interface $DispensibleContainerItem extends IDispensibleContainerItemExtension {
   }

   @Mixin(Item.Properties.class)
   public abstract static class $ItemProperties implements IItemPropertiesExtensions {
   }

   @Mixin(TooltipFlag.class)
   public interface $TooltipFlag extends TooltipFlagExtension {
   }

   @Mixin(BlockAndTintGetter.class)
   public interface $BlockAndTintGetter extends IBlockAndTintGetterExtension {
   }

   @Mixin(BlockGetter.class)
   public interface $BlockGetter extends IBlockGetterExtension {
   }

   @Mixin(LevelReader.class)
   public interface $LevelReader extends ILevelReaderExtension {
   }

   @Mixin(BucketPickup.class)
   public interface $BucketPickup extends IBucketPickupExtension {
   }

   @Mixin(DeadBushBlock.class)
   public abstract static class $DeadBushBlock implements IShearable {
   }

   @Mixin(Fallable.class)
   public interface $Fallable extends IFallableExtension {
   }

   @Mixin(LeavesBlock.class)
   public abstract static class $LeavesBlock implements IShearable {
   }

   @Mixin(SeagrassBlock.class)
   public abstract static class $SeagrassBlock implements IShearable {
   }

   @Mixin(TallGrassBlock.class)
   public abstract static class $TallGrassBlock implements IShearable {
   }

   @Mixin(VineBlock.class)
   public abstract static class $VineBlock implements IShearable {
   }

   @Mixin(WebBlock.class)
   public abstract static class $WebBlock implements IShearable {
   }
}
