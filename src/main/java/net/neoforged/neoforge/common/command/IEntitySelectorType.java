package net.neoforged.neoforge.common.command;

public interface IEntitySelectorType {
   public abstract net.minecraft.commands.arguments.selector.EntitySelector build(net.minecraft.commands.arguments.selector.EntitySelectorParser p0);
   public abstract net.minecraft.network.chat.Component getSuggestionTooltip();
}
