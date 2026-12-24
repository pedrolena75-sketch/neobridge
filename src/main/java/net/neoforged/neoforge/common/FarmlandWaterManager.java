package net.neoforged.neoforge.common;

public class FarmlandWaterManager {
   private static final boolean DEBUG = false;
   private static final java.util.Map<net.minecraft.world.level.LevelReader, java.util.Map<net.minecraft.world.level.ChunkPos, net.neoforged.neoforge.common.ticket.ChunkTicketManager<net.minecraft.world.phys.Vec3>>> customWaterHandler = null;
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   public FarmlandWaterManager() {
   }
   public static <T extends net.neoforged.neoforge.common.ticket.SimpleTicket<net.minecraft.world.phys.Vec3>> T addCustomTicket(net.minecraft.world.level.Level p0, T p1, net.minecraft.world.level.ChunkPos p2, net.minecraft.world.level.ChunkPos... p3) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, null, FarmlandWaterManager.class, "net/neoforged/neoforge/common/FarmlandWaterManager", "addCustomTicket");
   }
   public static net.neoforged.neoforge.common.ticket.AABBTicket addAABBTicket(net.minecraft.world.level.Level p0, net.minecraft.world.phys.AABB p1) {
      return (net.neoforged.neoforge.common.ticket.AABBTicket)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.ticket.AABBTicket.class, null, FarmlandWaterManager.class, "net/neoforged/neoforge/common/FarmlandWaterManager", "addAABBTicket");
   }
   private static double getDistanceSq(net.minecraft.world.level.ChunkPos p0, net.minecraft.world.phys.Vec3 p1) {
      return 0.0D;
   }
   public static boolean hasBlockWaterTicket(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1) {
      return false;
   }
   static void removeTickets(net.minecraft.world.level.chunk.ChunkAccess p0) {
   }
   private static net.neoforged.neoforge.common.ticket.ChunkTicketManager<net.minecraft.world.phys.Vec3> getTicketManager(net.minecraft.world.level.ChunkPos p0, net.minecraft.world.level.LevelReader p1) {
      return (net.neoforged.neoforge.common.ticket.ChunkTicketManager<net.minecraft.world.phys.Vec3>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.ticket.ChunkTicketManager.class, null, FarmlandWaterManager.class, "net/neoforged/neoforge/common/FarmlandWaterManager", "getTicketManager");
   }
}
