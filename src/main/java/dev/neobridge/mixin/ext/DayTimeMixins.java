package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Dynamic;
import dev.neobridge.ext.DayTimeSpeed;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dias mais compridos ou mais curtos (setDayTimePerTick, /neoforge day), gravados no level.dat com os nomes do NeoForge. */
public final class DayTimeMixins {
   private DayTimeMixins() {
   }

   @Mixin(Level.class)
   public abstract static class Levels implements DayTimeSpeed.Holder {
      @Shadow
      public abstract LevelData getLevelData();

      @Unique
      private final DayTimeSpeed neobridge$own = new DayTimeSpeed();

      @Override
      public DayTimeSpeed neobridge$dayTime() {
         return this.getLevelData() instanceof DayTimeSpeed.Holder saved ? saved.neobridge$dayTime() : this.neobridge$own;
      }

      public float getDayTimeFraction() {
         return this.neobridge$dayTime().fraction;
      }

      public void setDayTimeFraction(float fraction) {
         this.neobridge$dayTime().fraction = fraction;
      }

      public float getDayTimePerTick() {
         return this.neobridge$dayTime().perTick;
      }

      public void setDayTimePerTick(float perTick) {
         DayTimeSpeed.set((Level)(Object)this, perTick);
      }
   }

   @Mixin(PrimaryLevelData.class)
   public abstract static class Saved implements DayTimeSpeed.Holder {
      @Unique
      private final DayTimeSpeed neobridge$dayTime = new DayTimeSpeed();

      @Override
      public DayTimeSpeed neobridge$dayTime() {
         return this.neobridge$dayTime;
      }

      @ModifyReturnValue(method = "parse", at = @At("RETURN"))
      private static PrimaryLevelData neobridge$load(PrimaryLevelData data, @Local(argsOnly = true) Dynamic<?> tag) {
         DayTimeSpeed speed = ((DayTimeSpeed.Holder)data).neobridge$dayTime();
         speed.fraction = tag.get("neoDayTimeFraction").asFloat(0.0F);
         speed.perTick = tag.get("neoDayTimePerTick").asFloat(-1.0F);
         return data;
      }

      @Inject(method = "setTagData", at = @At("TAIL"))
      private void neobridge$save(RegistryAccess registries, CompoundTag tag, CompoundTag player, CallbackInfo ci) {
         tag.putFloat("neoDayTimeFraction", this.neobridge$dayTime.fraction);
         tag.putFloat("neoDayTimePerTick", this.neobridge$dayTime.perTick);
      }
   }

   @Mixin(DerivedLevelData.class)
   public abstract static class Derived implements DayTimeSpeed.Holder {
      @Shadow
      @Final
      private ServerLevelData wrapped;

      @Override
      public DayTimeSpeed neobridge$dayTime() {
         return ((DayTimeSpeed.Holder)this.wrapped).neobridge$dayTime();
      }
   }

   @Mixin(ServerLevel.class)
   public abstract static class ServerTick {
      @ModifyArg(method = "tickTime", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"))
      private long neobridge$advance(long next) {
         return next - 1L + DayTimeSpeed.of((Level)(Object)this).advance();
      }
   }

   @Mixin(MinecraftServer.class)
   public abstract static class Sync {
      @Inject(method = "synchronizeTime", at = @At("TAIL"))
      private void neobridge$speed(ServerLevel level, CallbackInfo ci) {
         for (ServerPlayer player : level.players()) {
            DayTimeSpeed.send(player, level);
         }
      }
   }

   @Mixin(PlayerList.class)
   public abstract static class Join {
      @Inject(method = "sendLevelInfo", at = @At("TAIL"))
      private void neobridge$speed(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
         DayTimeSpeed.send(player, level);
      }
   }

   /** As noites sem dormir (fantasmas) contam pela hora do mundo, que com dias compridos nao anda em todos os ticks. */
   @Mixin(Player.class)
   public abstract static class Rest {
      @Unique
      private long neobridge$lastDayTime = -1L;

      @WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;awardStat(Lnet/minecraft/resources/ResourceLocation;)V"))
      private boolean neobridge$rest(Player player, ResourceLocation stat) {
         if (stat != Stats.TIME_SINCE_REST || !(player.level() instanceof ServerLevel level) || !level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            return true;
         }

         boolean moved = this.neobridge$lastDayTime != level.getDayTime();
         this.neobridge$lastDayTime = level.getDayTime();
         return moved;
      }
   }
}
