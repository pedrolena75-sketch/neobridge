package dev.neobridge.capability;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.common.capabilities.Capability;
import net.neoforged.neoforge.common.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.common.util.LazyOptional;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.AttachCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * As capabilities do Forge por cima das do NeoForge, que o NeoBridge ja liga a Transfer API do Fabric. Um mod Forge que
 * pergunte por um IItemHandler a um bau vanilla, a uma maquina de um mod Fabric ou a um bloco de outro mod Forge recebe
 * a mesma resposta.
 *
 * <p>As capabilities proprias de um mod (interfaces que so ele conhece) nao tem equivalente no NeoForge: essas vivem
 * so entre mods Forge, pelo getCapability de cada objeto e pelo AttachCapabilitiesEvent.
 */
public final class ForgeCaps {
   /** Evita voltar ao Fabric em circulo quando e o Fabric que esta a perguntar a um mod Forge. */
   private static final ThreadLocal<Boolean> INSIDE = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final Map<Object, Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider>> ATTACHED =
      Collections.synchronizedMap(new WeakHashMap<>());
   /** Ninguem pendurou nada? Entao o save de cada BlockEntity nao paga nada por isto. */
   private static volatile boolean anyAttached;
   /** NBT lido do save a espera de que as capabilities desse objeto sejam criadas. */
   private static final Map<Object, Saved> PENDING = Collections.synchronizedMap(new WeakHashMap<>());

   private record Saved(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
   }

   private ForgeCaps() {
   }

   private static BlockCapability<?, Direction> blockCap(Class<?> type) {
      if (type == IItemHandler.class) {
         return Capabilities.ItemHandler.BLOCK;
      } else if (type == IFluidHandler.class) {
         return Capabilities.FluidHandler.BLOCK;
      } else {
         return type == IEnergyStorage.class ? Capabilities.EnergyStorage.BLOCK : null;
      }
   }

   private static ItemCapability<?, Void> itemCap(Class<?> type) {
      if (type == IItemHandler.class) {
         return Capabilities.ItemHandler.ITEM;
      } else if (type == IFluidHandlerItem.class || type == IFluidHandler.class) {
         return Capabilities.FluidHandler.ITEM;
      } else {
         return type == IEnergyStorage.class ? Capabilities.EnergyStorage.ITEM : null;
      }
   }

   private static EntityCapability<?, Direction> entityCap(Class<?> type) {
      if (type == IItemHandler.class) {
         return Capabilities.ItemHandler.ENTITY_AUTOMATION;
      } else if (type == IFluidHandler.class) {
         return Capabilities.FluidHandler.ENTITY;
      } else {
         return type == IEnergyStorage.class ? Capabilities.EnergyStorage.ENTITY : null;
      }
   }

   /** O que os mods penduraram neste objeto (o evento e disparado uma vez por objeto). */
   private static <O> Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider> attached(Class<O> type, O object) {
      Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider> known = ATTACHED.get(object);
      if (known != null) {
         return known;
      }

      Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider> found = Map.of();
      if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS instanceof dev.neobridge.event.BridgeEventBus bus
         && bus.hasListeners(AttachCapabilitiesEvent.class)) {
         AttachCapabilitiesEvent<O> event = new AttachCapabilitiesEvent<>(type, object);
         bus.post(event);
         found = event.getCapabilities();
      }

      ATTACHED.put(object, found);
      if (!found.isEmpty()) {
         anyAttached = true;
      }

      // O que veio do save, se o objeto ja tinha capabilities guardadas. So se tira do PENDING havendo quem o leia:
      // se nenhum mod pendurou nada (o mod foi desligado, ou o listener dele nao se aplica a este objeto), o NBT fica
      // la para o save o devolver tal e qual, em vez de desaparecer sem ninguem o ter lido.
      if (!found.isEmpty()) {
         Saved saved = PENDING.remove(object);
         if (saved != null) {
            load(found, saved.tag(), saved.registries());
         }
      }

      return found;
   }

   /** As capabilities penduradas neste objeto que se guardam no save. */
   public static net.minecraft.nbt.CompoundTag save(Object object, net.minecraft.core.HolderLookup.Provider registries) {
      // Veio do save e ninguem perguntou por estas capabilities desde ai, por isso as providers nem chegaram a existir:
      // devolve-se o mesmo NBT. Sem isto um chunk que recarregue e volte a gravar sem ninguem lhe tocar perdia os dados.
      if (!PENDING.isEmpty()) {
         Saved pending = PENDING.get(object);
         if (pending != null) {
            return pending.tag();
         }
      }

      if (!anyAttached) {
         return null;
      }

      Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider> providers = ATTACHED.get(object);
      if (providers == null || providers.isEmpty()) {
         return null;
      }

      net.minecraft.nbt.CompoundTag out = new net.minecraft.nbt.CompoundTag();
      for (Map.Entry<net.minecraft.resources.ResourceLocation, ICapabilityProvider> e : providers.entrySet()) {
         if (e.getValue() instanceof net.neoforged.neoforge.common.capabilities.ICapabilitySerializable<?> serializable) {
            try {
               net.minecraft.nbt.Tag tag = serializable.serializeNBT(registries);
               if (tag != null) {
                  out.put(e.getKey().toString(), tag);
               }
            } catch (RuntimeException ex) {
               dev.neobridge.NeoBridge.LOG.error("Falha a guardar a capability {}", e.getKey(), ex);
            }
         }
      }

      return out.isEmpty() ? null : out;
   }

   /** Guarda o que veio do save ate as capabilities deste objeto serem criadas. */
   public static void loadLater(Object object, net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider> providers = ATTACHED.get(object);
      if (providers != null && !providers.isEmpty()) {
         load(providers, tag, registries);
      } else {
         PENDING.put(object, new Saved(tag, registries));
      }
   }

   @SuppressWarnings("unchecked")
   private static void load(
      Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider> providers,
      net.minecraft.nbt.CompoundTag tag,
      net.minecraft.core.HolderLookup.Provider registries
   ) {
      for (Map.Entry<net.minecraft.resources.ResourceLocation, ICapabilityProvider> e : providers.entrySet()) {
         net.minecraft.nbt.Tag saved = tag.get(e.getKey().toString());
         if (saved != null && e.getValue() instanceof net.neoforged.neoforge.common.capabilities.ICapabilitySerializable<?> serializable) {
            try {
               ((net.neoforged.neoforge.common.capabilities.ICapabilitySerializable<net.minecraft.nbt.Tag>)serializable).deserializeNBT(registries, saved);
            } catch (RuntimeException ex) {
               dev.neobridge.NeoBridge.LOG.error("Falha a ler a capability {} do save", e.getKey(), ex);
            }
         }
      }
   }


   private static <T> LazyOptional<T> fromAttached(
      Map<net.minecraft.resources.ResourceLocation, ICapabilityProvider> providers, Capability<T> cap, Direction side
   ) {
      for (ICapabilityProvider provider : providers.values()) {
         LazyOptional<T> result = provider.getCapability(cap, side);
         if (result != null && result.isPresent()) {
            return result;
         }
      }

      return LazyOptional.empty();
   }

   @SuppressWarnings("unchecked")
   private static <T> LazyOptional<T> wrap(Object value) {
      return value == null ? LazyOptional.empty() : LazyOptional.of(() -> (T)value);
   }

   /** Resposta por omissao de um BlockEntity (os mods Forge sobrepoem este metodo e chamam super). */
   public static <T> LazyOptional<T> ofBlockEntity(BlockEntity blockEntity, Capability<T> cap, Direction side) {
      LazyOptional<T> attached = fromAttached(attached(BlockEntity.class, blockEntity), cap, side);
      if (attached.isPresent() || INSIDE.get()) {
         return attached;
      }

      BlockCapability<?, Direction> neo = blockCap(cap.getType());
      if (neo == null || blockEntity.getLevel() == null) {
         return LazyOptional.empty();
      }

      INSIDE.set(Boolean.TRUE);

      LazyOptional<T> var6;
      try {
         var6 = wrap(neo.getCapability(blockEntity.getLevel(), blockEntity.getBlockPos(), blockEntity.getBlockState(), blockEntity, side));
      } finally {
         INSIDE.set(Boolean.FALSE);
      }

      return var6;
   }

   /** Resposta por omissao de um ItemStack. */
   public static <T> LazyOptional<T> ofItemStack(ItemStack stack, Capability<T> cap, Direction side) {
      LazyOptional<T> attached = fromAttached(attached(ItemStack.class, stack), cap, side);
      if (attached.isPresent() || INSIDE.get()) {
         return attached;
      }

      ItemCapability<?, Void> neo = itemCap(cap.getType());
      if (neo == null) {
         return LazyOptional.empty();
      }

      INSIDE.set(Boolean.TRUE);

      LazyOptional<T> var5;
      try {
         var5 = wrap(neo.getCapability(stack, null));
      } finally {
         INSIDE.set(Boolean.FALSE);
      }

      return var5;
   }

   /** Resposta por omissao de uma entidade. */
   public static <T> LazyOptional<T> ofEntity(Entity entity, Capability<T> cap, Direction side) {
      LazyOptional<T> attached = fromAttached(attached(Entity.class, entity), cap, side);
      if (attached.isPresent() || INSIDE.get()) {
         return attached;
      }

      EntityCapability<?, Direction> neo = entityCap(cap.getType());
      if (neo == null) {
         return LazyOptional.empty();
      }

      INSIDE.set(Boolean.TRUE);

      LazyOptional<T> var5;
      try {
         var5 = wrap(neo.getCapability(entity, side));
      } finally {
         INSIDE.set(Boolean.FALSE);
      }

      return var5;
   }

   /** So o que o proprio objeto e os mods dao, sem voltar ao Fabric: e por aqui que o Fabric pergunta aos mods Forge. */
   public static <T> T provided(Object object, Capability<T> cap, Direction side) {
      if (!(object instanceof ICapabilityProvider provider)) {
         return null;
      }

      boolean outer = INSIDE.get();
      INSIDE.set(Boolean.TRUE);

      T var6;
      try {
         var6 = provider.getCapability(cap, side).orElse(null);
      } finally {
         INSIDE.set(outer);
      }

      return var6;
   }
}
