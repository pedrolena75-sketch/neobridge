package net.neoforged.neoforge.common.command;

public class EntitySelectorManager {
   private static final java.util.HashMap<java.lang.String, net.neoforged.neoforge.common.command.IEntitySelectorType> REGISTRY = null;
   public EntitySelectorManager() {
   }
   public static void register(java.lang.String p0, net.neoforged.neoforge.common.command.IEntitySelectorType p1) {
   }
   public static net.minecraft.commands.arguments.selector.EntitySelector parseSelector(net.minecraft.commands.arguments.selector.EntitySelectorParser p0) {
      return (net.minecraft.commands.arguments.selector.EntitySelector)dev.neobridge.runtime.LateLink.stub(net.minecraft.commands.arguments.selector.EntitySelector.class, null, EntitySelectorManager.class, "net/neoforged/neoforge/common/command/EntitySelectorManager", "parseSelector");
   }
   public static void fillSelectorSuggestions(com.mojang.brigadier.suggestion.SuggestionsBuilder p0) {
   }
}
