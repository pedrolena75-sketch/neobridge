/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.scores.Scoreboard;
import org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class ClientCommandSourceStack extends CommandSourceStack {
   public ClientCommandSourceStack(CommandSource source, Vec3 position, Vec2 rotation, int permission, String plainTextName, Component displayName, Entity executing) {
      super(source, position, rotation, null, permission, plainTextName, displayName, null, executing);
   }

   @Override
   public Collection<String> getOnlinePlayerNames() {
      return Minecraft.getInstance().getConnection().getOnlinePlayers().stream().map(e -> e.getProfile().getName()).collect(Collectors.toList());
   }

   @Override
   public Set<ResourceKey<Level>> levels() {
      return Minecraft.getInstance().getConnection().levels();
   }

   public Level getUnsidedLevel() {
      return Minecraft.getInstance().level;
   }

    /**
     * Sends a success message without attempting to get the server side list of admins
     */
    @Override
    public void sendSuccess(Supplier<Component> message, boolean sendToAdmins) {
        //Don't send the message to admins, as that requires querying the server for the list of admins, and would cause a NPE
        super.sendSuccess(message, false);
    }

    /**
     * {@return the list of teams from the client side}
     */
    @Override
    public Collection<String> getAllTeams() {
        return getScoreboard().getTeamNames();
    }

    /**
     * @throws UnsupportedOperationException
     *                                       because the server isn't available on the client
     */
    @Override
    public MinecraftServer getServer() {
        throw new UnsupportedOperationException("Attempted to get server in client command");
    }

    /**
     * @throws UnsupportedOperationException
     *                                       because the server side level isn't available on the client side
     */
    @Override
    public ServerLevel getLevel() {
        throw new UnsupportedOperationException("Attempted to get server level in client command");
    }

   private static net.minecraft.client.multiplayer.ClientPacketListener connection() {
      return Minecraft.getInstance().getConnection();
   }

   @Override
    public CompletableFuture<Suggestions> suggestRegistryElements(
            ResourceKey<? extends Registry<?>> registry,
            SharedSuggestionProvider.ElementSuggestionType suggestionType,
            SuggestionsBuilder suggestionsBuilder,
            CommandContext<?> context) {
        if (registry == Registries.RECIPE) {
            // TODO 1.21.2: Not sure what to do here as the client doesn't receive recipe names. Letting super get called will cause an NPE on this.server.
            return Suggestions.empty();
        } else if (registry == Registries.ADVANCEMENT) {
            //Only suggest from advancements that are visible to the player
            return SharedSuggestionProvider.suggestResource(connection().getAdvancements().getTree().nodes().stream().map(node -> node.holder().id()), suggestionsBuilder);
        }
        return super.suggestRegistryElements(registry, suggestionType, suggestionsBuilder, context);
    }

   @Override
   public net.minecraft.core.RegistryAccess registryAccess() {
      return connection().registryAccess();
   }

   @Override
   public net.minecraft.world.flag.FeatureFlagSet enabledFeatures() {
      return connection().enabledFeatures();
   }

   public net.minecraft.world.scores.Scoreboard getScoreboard() {
      return connection().scoreboard();
   }

   public net.minecraft.advancements.AdvancementHolder getAdvancement(net.minecraft.resources.ResourceLocation id) {
      return connection().getAdvancements().get(id);
   }
}
