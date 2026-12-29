package dev.neobridge.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.neobridge.NeoBridge;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.ClientCommandSourceStack;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Comandos de cliente do NeoForge: interceptados antes de irem para o servidor e executados localmente. */
final class ClientCommandBridge {
   private static CommandDispatcher<CommandSourceStack> dispatcher;

   private ClientCommandBridge() {
   }

   static void install() {
      ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
         CommandDispatcher<CommandSourceStack> d = new CommandDispatcher<>();
         net.neoforged.neoforge.client.command.ClientConfigCommand.register(d);
         NeoForge.EVENT_BUS.post(new RegisterClientCommandsEvent(d, CommandBuildContext.simple(handler.registryAccess(), handler.enabledFeatures())));
         dispatcher = d.getRoot().getChildren().isEmpty() ? null : d;
      });
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> dispatcher = null);
      ClientSendMessageEvents.ALLOW_COMMAND.register(command -> {
         CommandDispatcher<CommandSourceStack> d = dispatcher;
         LocalPlayer player = Minecraft.getInstance().player;
         if (d == null || player == null) {
            return true;
         }

         CommandSourceStack source = source(player);
         ParseResults<CommandSourceStack> parse = d.parse(command, source);
         if (parse.getContext().getNodes().isEmpty()) {
            return true;
         }

         try {
            d.execute(parse);
         } catch (CommandSyntaxException e) {
            // so o principio e que e de cliente (/config showfile): o resto pode ser um comando do servidor
            if (e.getType() == CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand()
               || e.getType() == CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument()) {
               return true;
            }

            player.displayClientMessage(Component.literal(e.getMessage()).withStyle(ChatFormatting.RED), false);
         } catch (RuntimeException e) {
            NeoBridge.LOG.error("Comando de cliente '{}' falhou", command, e);
            player.displayClientMessage(Component.literal("Erro ao executar o comando: " + e.getMessage()).withStyle(ChatFormatting.RED), false);
         }

         return false;
      });
   }

   private static CommandSourceStack source(LocalPlayer player) {
      CommandSource output = new CommandSource() {
         @Override
         public void sendSystemMessage(Component component) {
            player.displayClientMessage(component, false);
         }

         @Override
         public boolean acceptsSuccess() {
            return true;
         }

         @Override
         public boolean acceptsFailure() {
            return true;
         }

         @Override
         public boolean shouldInformAdmins() {
            return false;
         }
      };
      return new ClientCommandSourceStack(output, player.position(), player.getRotationVector(), 4, player.getName().getString(), player.getDisplayName(), player);
   }
}
