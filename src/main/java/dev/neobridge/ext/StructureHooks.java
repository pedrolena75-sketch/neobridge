package dev.neobridge.ext;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

/** Os processadores de estruturas do NeoForge recebem tambem a estrutura e podem mexer nas criaturas dela. */
public final class StructureHooks {
   public static final ThreadLocal<StructureTemplate> TEMPLATE = new ThreadLocal<>();
   public static final ThreadLocal<com.llamalad7.mixinextras.injector.wrapoperation.Operation<java.util.List<StructureTemplate.StructureBlockInfo>>> CALL = new ThreadLocal<>();

   private StructureHooks() {
   }

   public interface Processor {
      default StructureTemplate.StructureBlockInfo process(
         LevelReader level, BlockPos offset, BlockPos pos, StructureTemplate.StructureBlockInfo original, StructureTemplate.StructureBlockInfo current,
         StructurePlaceSettings settings, StructureTemplate template
      ) {
         return ((StructureProcessor)this).processBlock(level, offset, pos, original, current, settings);
      }

      default StructureTemplate.StructureEntityInfo processEntity(
         LevelReader level, BlockPos seedPos, StructureTemplate.StructureEntityInfo original, StructureTemplate.StructureEntityInfo current,
         StructurePlaceSettings settings, StructureTemplate template
      ) {
         return current;
      }
   }

   public static List<StructureTemplate.StructureEntityInfo> processEntityInfos(
      StructureTemplate template, LevelAccessor level, BlockPos offset, StructurePlaceSettings settings, List<StructureTemplate.StructureEntityInfo> infos
   ) {
      List<StructureTemplate.StructureEntityInfo> out = new ArrayList<>();
      for (StructureTemplate.StructureEntityInfo original : infos) {
         Vec3 at = transformedVec3d(settings, original.pos).add(Vec3.atLowerCornerOf(offset));
         BlockPos blockPos = StructureTemplate.calculateRelativePosition(settings, original.blockPos).offset(offset);
         StructureTemplate.StructureEntityInfo info = new StructureTemplate.StructureEntityInfo(at, blockPos, original.nbt);
         for (StructureProcessor processor : settings.getProcessors()) {
            info = ((Processor)processor).processEntity(level, offset, original, info, settings, template);
            if (info == null) {
               break;
            }
         }

         if (info != null) {
            out.add(info);
         }
      }

      return out;
   }

   public static Vec3 transformedVec3d(StructurePlaceSettings settings, Vec3 pos) {
      return StructureTemplate.transform(pos, settings.getMirror(), settings.getRotation(), settings.getRotationPivot());
   }

   /** O placeEntities do jogo, com as posicoes ja certas. */
   public static void placeEntities(
      StructureTemplate template, ServerLevelAccessor level, BlockPos offset, StructurePlaceSettings settings, List<StructureTemplate.StructureEntityInfo> infos
   ) {
      for (StructureTemplate.StructureEntityInfo info : processEntityInfos(template, level, offset, settings, infos)) {
         if (settings.getBoundingBox() != null && !settings.getBoundingBox().isInside(info.blockPos)) {
            continue;
         }

         Vec3 at = info.pos;
         CompoundTag tag = info.nbt.copy();
         ListTag pos = new ListTag();
         pos.add(DoubleTag.valueOf(at.x));
         pos.add(DoubleTag.valueOf(at.y));
         pos.add(DoubleTag.valueOf(at.z));
         tag.put("Pos", pos);
         tag.remove("UUID");
         try {
            EntityType.create(tag, level.getLevel(), EntitySpawnReason.STRUCTURE).ifPresent(entity -> {
               float turn = entity.rotate(settings.getRotation());
               turn += entity.mirror(settings.getMirror()) - entity.getYRot();
               entity.moveTo(at.x, at.y, at.z, turn, entity.getXRot());
               if (settings.shouldFinalizeEntities() && entity instanceof Mob mob) {
                  mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(at)), EntitySpawnReason.STRUCTURE, null);
               }

               level.addFreshEntityWithPassengers(entity);
            });
         } catch (Exception ignored) {
            // como no jogo: uma criatura estragada nao impede o resto da estrutura
         }
      }
   }
}
