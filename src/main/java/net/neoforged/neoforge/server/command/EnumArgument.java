package net.neoforged.neoforge.server.command;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

public class EnumArgument<T extends Enum<T>> implements ArgumentType<T> {
   private static final DynamicCommandExceptionType INVALID_ENUM = new DynamicCommandExceptionType(
      found -> Component.translatable("commands.neoforge.arguments.enum.invalid", found)
   );
   private final Class<T> enumClass;

   private EnumArgument(Class<T> enumClass) {
      this.enumClass = enumClass;
   }

   public static <R extends Enum<R>> EnumArgument<R> enumArgument(Class<R> enumClass) {
      return new EnumArgument<>(enumClass);
   }

   @Override
   public T parse(StringReader reader) throws CommandSyntaxException {
      String name = reader.readUnquotedString();
      try {
         return Enum.valueOf(this.enumClass, name);
      } catch (IllegalArgumentException e) {
         throw INVALID_ENUM.createWithContext(reader, name);
      }
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return SharedSuggestionProvider.suggest(Arrays.stream(this.enumClass.getEnumConstants()).map(Enum::name), builder);
   }

   @Override
   public Collection<String> getExamples() {
      return Arrays.stream(this.enumClass.getEnumConstants()).map(Enum::name).collect(Collectors.toList());
   }

   public static class Info<T extends Enum<T>> implements ArgumentTypeInfo<EnumArgument<T>, EnumArgument.Info<T>.Template> {
      @Override
      public void serializeToNetwork(EnumArgument.Info<T>.Template template, FriendlyByteBuf buffer) {
         buffer.writeUtf(template.enumClass.getName());
      }

      @SuppressWarnings("unchecked")
      @Override
      public EnumArgument.Info<T>.Template deserializeFromNetwork(FriendlyByteBuf buffer) {
         try {
            return new EnumArgument.Info<T>.Template((Class<T>)Class.forName(buffer.readUtf()));
         } catch (ClassNotFoundException e) {
            return null;
         }
      }

      @Override
      public void serializeToJson(EnumArgument.Info<T>.Template template, JsonObject json) {
         json.addProperty("enum", template.enumClass.getName());
      }

      @Override
      public EnumArgument.Info<T>.Template unpack(EnumArgument<T> argument) {
         return new EnumArgument.Info<T>.Template(argument.enumClass);
      }

      public class Template implements ArgumentTypeInfo.Template<EnumArgument<T>> {
         final Class<T> enumClass;

         Template(Class<T> enumClass) {
            this.enumClass = enumClass;
         }

         @Override
         public EnumArgument<T> instantiate(CommandBuildContext context) {
            return new EnumArgument<>(this.enumClass);
         }

         @Override
         public ArgumentTypeInfo<EnumArgument<T>, ?> type() {
            return EnumArgument.Info.this;
         }
      }
   }
}
