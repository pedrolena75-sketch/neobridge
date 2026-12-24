package net.neoforged.neoforge.common.util;

public interface AttributeTooltipContext extends net.minecraft.world.item.Item.TooltipContext {
   public abstract net.minecraft.world.entity.player.Player player();
   public abstract net.minecraft.world.item.TooltipFlag flag();
   public static net.neoforged.neoforge.common.util.AttributeTooltipContext of(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.Item.TooltipContext p1, net.minecraft.world.item.TooltipFlag p2) {
      return (net.neoforged.neoforge.common.util.AttributeTooltipContext)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.util.AttributeTooltipContext.class, null, AttributeTooltipContext.class, "net/neoforged/neoforge/common/util/AttributeTooltipContext", "of");
   }
}
