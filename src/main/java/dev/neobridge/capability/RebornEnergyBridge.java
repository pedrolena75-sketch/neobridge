package dev.neobridge.capability;

import dev.neobridge.NeoBridge;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Energia: IEnergyStorage (FE) do NeoForge &lt;-&gt; EnergyStorage da Team Reborn Energy, a API de energia comum dos
 * mods Fabric (Tech Reborn, Modern Industrialization...). 1 FE = 1 E. So ativa se o mod "team_reborn_energy" estiver
 * instalado; usa reflexao porque o NeoBridge nao depende dele.
 */
public final class RebornEnergyBridge {
   private static final String API = "team.reborn.energy.api.EnergyStorage";
   private static Class<?> api;
   private static BlockApiLookup<Object, Direction> sided;
   private static Method insert;
   private static Method extract;
   private static Method amount;
   private static Method capacity;
   private static Method supportsInsertion;
   private static Method supportsExtraction;

   private RebornEnergyBridge() {
   }

   @SuppressWarnings("unchecked")
   private static boolean load() {
      if (api != null) {
         return true;
      }

      if (!FabricLoader.getInstance().isModLoaded("team_reborn_energy")) {
         return false;
      }

      try {
         Class<?> cls = Class.forName(API);
         sided = (BlockApiLookup<Object, Direction>)cls.getField("SIDED").get(null);
         insert = cls.getMethod("insert", long.class, TransactionContext.class);
         extract = cls.getMethod("extract", long.class, TransactionContext.class);
         amount = cls.getMethod("getAmount");
         capacity = cls.getMethod("getCapacity");
         supportsInsertion = cls.getMethod("supportsInsertion");
         supportsExtraction = cls.getMethod("supportsExtraction");
         api = cls;
         return true;
      } catch (ReflectiveOperationException | LinkageError e) {
         NeoBridge.LOG.warn("Team Reborn Energy presente mas com API inesperada; ponte de energia desligada: {}", e.toString());
         return false;
      }
   }

   /** Maquinas NeoForge passam a ser vistas pelos cabos/maquinas Fabric. Devolve quantos blocos foram exportados. */
   public static int exportBlocks() {
      Set<Block> blocks = Capabilities.EnergyStorage.BLOCK.neobridge$blocks();
      if (blocks.isEmpty() || !load()) {
         return 0;
      }

      sided.registerForBlocks((level, pos, state, be, side) -> {
         IEnergyStorage storage = Capabilities.EnergyStorage.BLOCK.neobridge$provided(level, pos, state, be, side);
         return storage == null ? null : export(storage, List.of("energy", level, pos.immutable()));
      }, blocks.toArray(Block[]::new));
      NeoBridge.LOG.info("Team Reborn Energy: {} bloco(s) com energia de mods NeoForge", blocks.size());
      return blocks.size();
   }

   /** Fallback: um mod NeoForge pede IEnergyStorage a um bloco de um mod Fabric. */
   static IEnergyStorage find(Level level, BlockPos pos, BlockState state, BlockEntity be, Direction side) {
      if (!load()) {
         return null;
      }

      Object storage = sided.find(level, pos, state, be, side);
      return storage == null ? null : new Imported(storage);
   }

   private static Object export(IEnergyStorage storage, Object owner) {
      InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
         case "insert" -> {
            TransactionContext tx = (TransactionContext)args[1];
            int accepted = storage.receiveEnergy(clamp((Long)args[0]), true);
            if (accepted <= 0 || !DeferredOps.claim(tx, owner, 0)) {
               yield 0L;
            }

            DeferredOps.onCommit(tx, () -> storage.receiveEnergy(accepted, false));
            yield (long)accepted;
         }
         case "extract" -> {
            TransactionContext tx = (TransactionContext)args[1];
            int given = storage.extractEnergy(clamp((Long)args[0]), true);
            if (given <= 0 || !DeferredOps.claim(tx, owner, 1)) {
               yield 0L;
            }

            DeferredOps.onCommit(tx, () -> storage.extractEnergy(given, false));
            yield (long)given;
         }
         case "getAmount" -> (long)storage.getEnergyStored();
         case "getCapacity" -> (long)storage.getMaxEnergyStored();
         case "supportsInsertion" -> storage.canReceive();
         case "supportsExtraction" -> storage.canExtract();
         case "equals" -> proxy == args[0];
         case "hashCode" -> System.identityHashCode(proxy);
         case "toString" -> "NeoForgeEnergy[" + storage + "]";
         default -> method.isDefault() ? InvocationHandler.invokeDefault(proxy, method, args) : null;
      };
      return Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[]{api}, handler);
   }

   private static int clamp(long value) {
      return (int)Math.max(0L, Math.min(Integer.MAX_VALUE, value));
   }

   /** EnergyStorage do Fabric visto como IEnergyStorage. */
   private record Imported(Object storage) implements IEnergyStorage {
      private long call(Method method, int max, boolean simulate) {
         try (Transaction tx = FabricTransactions.open()) {
            long moved = (Long)method.invoke(this.storage, (long)max, tx);
            if (!simulate) {
               tx.commit();
            }

            return moved;
         } catch (ReflectiveOperationException e) {
            return 0L;
         }
      }

      private Object get(Method method) {
         try {
            return method.invoke(this.storage);
         } catch (ReflectiveOperationException e) {
            return null;
         }
      }

      @Override
      public int receiveEnergy(int toReceive, boolean simulate) {
         return toReceive <= 0 ? 0 : clamp(this.call(insert, toReceive, simulate));
      }

      @Override
      public int extractEnergy(int toExtract, boolean simulate) {
         return toExtract <= 0 ? 0 : clamp(this.call(extract, toExtract, simulate));
      }

      @Override
      public int getEnergyStored() {
         return this.get(amount) instanceof Long l ? clamp(l) : 0;
      }

      @Override
      public int getMaxEnergyStored() {
         return this.get(capacity) instanceof Long l ? clamp(l) : 0;
      }

      @Override
      public boolean canExtract() {
         return Boolean.TRUE.equals(this.get(supportsExtraction));
      }

      @Override
      public boolean canReceive() {
         return Boolean.TRUE.equals(this.get(supportsInsertion));
      }
   }
}
