package net.neoforged.neoforge.event.level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class LevelEvent extends Event {
   private final LevelAccessor level;

   public LevelEvent(LevelAccessor level) {
      this.level = level;
   }

   public LevelAccessor getLevel() {
      return this.level;
   }

   public static class Load extends LevelEvent {
      public Load(LevelAccessor level) {
         super(level);
      }
   }

   public static class Unload extends LevelEvent {
      public Unload(LevelAccessor level) {
         super(level);
      }
   }

   public static class Save extends LevelEvent {
      public Save(LevelAccessor level) {
         super(level);
      }
   }

   /** Lista de mobs que podem nascer numa posicao (ver NaturalSpawnerMixin). */
   public static class PotentialSpawns extends LevelEvent implements ICancellableEvent {
      private final MobCategory mobCategory;
      private final BlockPos pos;
      private final List<MobSpawnSettings.SpawnerData> list;
      private final List<MobSpawnSettings.SpawnerData> view;

      public PotentialSpawns(LevelAccessor level, MobCategory category, BlockPos pos, WeightedRandomList<MobSpawnSettings.SpawnerData> oldList) {
         super(level);
         this.mobCategory = category;
         this.pos = pos;
         this.list = new ArrayList<>(oldList.unwrap());
         this.view = Collections.unmodifiableList(this.list);
      }

      public MobCategory getMobCategory() {
         return this.mobCategory;
      }

      public BlockPos getPos() {
         return this.pos;
      }

      public List<MobSpawnSettings.SpawnerData> getSpawnerDataList() {
         return this.view;
      }

      public void addSpawnerData(MobSpawnSettings.SpawnerData data) {
         this.list.add(data);
      }

      public boolean removeSpawnerData(MobSpawnSettings.SpawnerData data) {
         return this.list.remove(data);
      }
   }
}
