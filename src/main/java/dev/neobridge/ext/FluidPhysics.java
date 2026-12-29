package dev.neobridge.ext;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.extensions.IFluidStateExtension;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * Os fluidos proprios dos mods NeoForge, que o jogo trata como ar por nao serem agua nem lava: a altura a que cada
 * entidade esta metida neles e a corrente que a empurra. A agua, a lava e os fluidos com essas etiquetas ficam para o jogo.
 */
public final class FluidPhysics {
   private FluidPhysics() {
   }

   /** Posto em Entity: altura por tipo de fluido, so dos fluidos de mods. */
   public interface Holder {
      Object2DoubleMap<FluidType> neobridge$fluids();
   }

   private static final class Flow {
      private Vec3 sum = Vec3.ZERO;
      private int count;
   }

   /** O tipo, se for de um mod e o jogo nao o tratar ja como agua ou lava; senao null. */
   public static FluidType own(FluidState state) {
      if (state.isEmpty() || state.is(FluidTags.WATER) || state.is(FluidTags.LAVA)) {
         return null;
      }

      FluidType type = ((IFluidStateExtension)(Object)state).getFluidType();
      return type.neobridge$isOwn() ? type : null;
   }

   /** @return se esta nalgum fluido de um mod */
   public static boolean update(Entity self) {
      Object2DoubleMap<FluidType> heights = ((Holder)self).neobridge$fluids();
      heights.clear();
      if (self.touchingUnloadedChunk()) {
         return false;
      }

      AABB box = self.getBoundingBox().deflate(0.001);
      Level level = self.level();
      Map<FluidType, Flow> flows = null;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int x = Mth.floor(box.minX); x < Mth.ceil(box.maxX); x++) {
         for (int y = Mth.floor(box.minY); y < Mth.ceil(box.maxY); y++) {
            for (int z = Mth.floor(box.minZ); z < Mth.ceil(box.maxZ); z++) {
               pos.set(x, y, z);
               FluidState state = level.getFluidState(pos);
               FluidType type = own(state);
               double top = type == null ? 0.0 : y + state.getHeight(level, pos);
               if (type == null || top < box.minY) {
                  continue;
               }

               double height = Math.max(top - box.minY, heights.getDouble(type));
               heights.put(type, height);
               if (((IEntityExtension)self).isPushedByFluid(type)) {
                  flows = flows == null ? new HashMap<>() : flows;
                  Flow flow = flows.computeIfAbsent(type, t -> new Flow());
                  Vec3 push = state.getFlow(level, pos);
                  flow.sum = flow.sum.add(height < 0.4 ? push.scale(height) : push);
                  flow.count++;
               }
            }
         }
      }

      if (flows != null) {
         flows.forEach((type, flow) -> push(self, type, flow));
      }

      return !heights.isEmpty();
   }

   private static void push(Entity self, FluidType type, Flow flow) {
      if (flow.sum.length() <= 0.0) {
         return;
      }

      Vec3 push = flow.sum.scale(1.0 / flow.count);
      if (!(self instanceof Player)) {
         push = push.normalize();
      }

      Vec3 motion = self.getDeltaMovement();
      push = push.scale(((IEntityExtension)self).getFluidMotionScale(type));
      if (Math.abs(motion.x) < 0.003 && Math.abs(motion.z) < 0.003 && push.length() < 0.0045) {
         push = push.normalize().scale(0.0045);
      }

      self.setDeltaMovement(motion.add(push));
   }

   /** Se esta num fluido de um mod em que saiba nadar. */
   public static boolean swims(Entity self) {
      return ((Holder)self).neobridge$fluids().keySet().stream().anyMatch(((IEntityExtension)self)::canSwimInFluidType);
   }

   /** Se esta tao fundo num fluido em que saiba nadar que tem de saltar para boiar. */
   public static boolean floats(Entity self) {
      IEntityExtension entity = (IEntityExtension)self;
      return entity.isInFluidType((type, height) -> entity.canSwimInFluidType(type) && height > self.getFluidJumpThreshold());
   }

   public static boolean swimsIn(Entity self, FluidType type) {
      return type != null && ((IEntityExtension)self).canSwimInFluidType(type);
   }
}
