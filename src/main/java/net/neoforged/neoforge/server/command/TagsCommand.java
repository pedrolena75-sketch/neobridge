package net.neoforged.neoforge.server.command;

class TagsCommand {
   private static final long PAGE_SIZE = 0L;
   private static final net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<net.minecraft.core.Registry<?>>> ROOT_REGISTRY_KEY = null;
   private static final com.mojang.brigadier.exceptions.DynamicCommandExceptionType UNKNOWN_REGISTRY = null;
   private static final com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType UNKNOWN_TAG = null;
   private static final com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType UNKNOWN_ELEMENT = null;
   TagsCommand() {
   }
   public static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TagsCommand.class, "net/neoforged/neoforge/server/command/TagsCommand", "register");
   }
   private static int listTags(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, int p1) {
      return 0;
   }
   private static int listTagElements(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, int p1) {
      return 0;
   }
   private static int queryElementTags(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, int p1) {
      return 0;
   }
   private static net.minecraft.network.chat.MutableComponent createMessage(net.minecraft.network.chat.MutableComponent p0, java.lang.String p1, java.lang.String p2, long p3, long p4, net.minecraft.ChatFormatting p5, java.util.function.Supplier<java.util.stream.Stream<java.lang.String>> p6) {
      return (net.minecraft.network.chat.MutableComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.MutableComponent.class, null, TagsCommand.class, "net/neoforged/neoforge/server/command/TagsCommand", "createMessage");
   }
   private static <O> O cast(java.lang.Object p0) {
      return (O)dev.neobridge.runtime.LateLink.stub(Object.class, null, TagsCommand.class, "net/neoforged/neoforge/server/command/TagsCommand", "cast");
   }
}
