package dev.neobridge.ext;

import io.netty.buffer.Unpooled;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.extensions.IMenuProviderExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import org.jetbrains.annotations.Nullable;

/**
 * Menus com dados extra: no NeoForge os bytes vao no pacote de abrir o menu. Aqui vao num pacote proprio, mesmo antes do
 * pacote vanilla, e o IContainerFactory do cliente recolhe-os. Assim serve para qualquer MenuType, tambem para as
 * subclasses dos mods (o Mekanism tem as suas e o ExtendedScreenHandlerType do Fabric recusava-as).
 */
public final class MenuBridge {
   private static byte[] pending;
   /** So no fio do servidor, entre o openMenu e o sendData. */
   @Nullable
   private static Consumer<RegistryFriendlyByteBuf> extraData;

   private MenuBridge() {
   }

   public record MenuData(byte[] data) implements CustomPacketPayload {
      public static final CustomPacketPayload.Type<MenuData> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("neobridge", "menu_data"));
      public static final StreamCodec<RegistryFriendlyByteBuf, MenuData> CODEC = ByteBufCodecs.BYTE_ARRAY.<RegistryFriendlyByteBuf>cast().map(MenuData::new, MenuData::data);

      @Override
      public CustomPacketPayload.Type<MenuData> type() {
         return TYPE;
      }
   }

   public static void register() {
      PayloadTypeRegistry.playS2C().register(MenuData.TYPE, MenuData.CODEC);
   }

   /** Do pacote MenuData, no fio do cliente; o pacote de abrir o menu chega logo a seguir. */
   public static void receive(byte[] data) {
      pending = data;
   }

   @Nullable
   public static RegistryFriendlyByteBuf takeData(Inventory inventory) {
      byte[] data = pending;
      pending = null;
      return data == null ? null : new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), inventory.player.registryAccess());
   }

   public static <T extends AbstractContainerMenu> MenuType<T> createMenuType(IContainerFactory<T> factory) {
      return new MenuType<>(factory, FeatureFlags.VANILLA_SET);
   }

   public static OptionalInt openMenu(Player player, @Nullable MenuProvider provider, @Nullable Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
      if (!(player instanceof ServerPlayer serverPlayer)) {
         return OptionalInt.empty();
      }

      extraData = extraDataWriter;
      try {
         return serverPlayer.openMenu(provider);
      } finally {
         extraData = null;
      }
   }

   /** Do ServerPlayer.openMenu, com o menu ja criado: os dados do proprio MenuProvider e depois os de quem o abriu. */
   public static void sendData(ServerPlayer player, MenuProvider provider, AbstractContainerMenu menu) {
      Consumer<RegistryFriendlyByteBuf> writer = extraData;
      extraData = null;
      RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
      try {
         ((IMenuProviderExtension)provider).writeClientSideData(menu, buf);
         if (writer != null) {
            writer.accept(buf);
         }

         if (writer != null || buf.isReadable()) {
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            ServerPlayNetworking.send(player, new MenuData(bytes));
         }
      } finally {
         buf.release();
      }
   }
}
