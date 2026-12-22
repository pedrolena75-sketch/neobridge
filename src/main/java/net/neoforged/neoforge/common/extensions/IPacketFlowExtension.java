package net.neoforged.neoforge.common.extensions;

import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.fml.LogicalSide;

public interface IPacketFlowExtension {
   private PacketFlow self() {
      return (PacketFlow)(Object)this;
   }

   default LogicalSide getReceptionSide() {
      return this.self() == PacketFlow.SERVERBOUND ? LogicalSide.SERVER : LogicalSide.CLIENT;
   }

   default boolean isClientbound() {
      return this.self() == PacketFlow.CLIENTBOUND;
   }

   default boolean isServerbound() {
      return this.self() == PacketFlow.SERVERBOUND;
   }
}
