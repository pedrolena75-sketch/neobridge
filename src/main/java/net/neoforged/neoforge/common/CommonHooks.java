/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.event.DifficultyChangeEvent;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.EnderManAngerEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDrownEvent;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.NoteBlockEvent;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Matcher;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

// Parcial: os ganchos que mods chamam diretamente.
public final class CommonHooks {
   private static final ThreadLocal<Player> CRAFTING_PLAYER = new ThreadLocal<>();

   private CommonHooks() {
   }

   public static net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent onDamageBlock(
      LivingEntity blocker, net.neoforged.neoforge.common.damagesource.DamageContainer container, boolean originalBlocked
   ) {
      net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent event = new net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent(
         blocker, container, originalBlocked
      );
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
      return event;
   }

   public static void setCraftingPlayer(Player player) {
      CRAFTING_PLAYER.set(player);
   }

   public static Player getCraftingPlayer() {
      return CRAFTING_PLAYER.get();
   }

   public static boolean canEntityDestroy(Level level, BlockPos pos, LivingEntity entity) {
      BlockState state = level.getBlockState(pos);
      return net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, entity)
         && ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)state).canEntityDestroy(level, pos, entity);
   }

   public static InteractionResult onInteractEntity(Player player, Entity entity, InteractionHand hand) {
      PlayerInteractEvent.EntityInteract event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player, hand, entity));
      return event.isCanceled() ? event.getCancellationResult() : null;
   }

   public static boolean onPlayerAttackTarget(Player player, Entity target) {
      return !NeoForge.EVENT_BUS.post(new AttackEntityEvent(player, target)).isCanceled();
   }

   public static net.neoforged.neoforge.event.level.BlockEvent.BreakEvent fireBlockBreak(
      Level level, net.minecraft.world.level.GameType gameType, net.minecraft.server.level.ServerPlayer player, BlockPos pos, BlockState state
   ) {
      net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event = new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, state, player);
      // como no NeoForge: modo aventura/espectador ou item que nao pode partir ja chegam cancelados
      if (gameType.isBlockPlacingRestricted() && player.blockActionRestricted(level, pos, gameType)
         || !player.getMainHandItem().getItem().canAttackBlock(state, level, pos, player)) {
         event.setCanceled(true);
      }

      return NeoForge.EVENT_BUS.post(event);
   }

   public static PlayerInteractEvent.LeftClickBlock onLeftClickBlock(
      Player player, BlockPos pos, net.minecraft.core.Direction face, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action action
   ) {
      PlayerInteractEvent.LeftClickBlock.Action converted = switch (action) {
         case STOP_DESTROY_BLOCK -> PlayerInteractEvent.LeftClickBlock.Action.STOP;
         case ABORT_DESTROY_BLOCK -> PlayerInteractEvent.LeftClickBlock.Action.ABORT;
         default -> PlayerInteractEvent.LeftClickBlock.Action.START;
      };
      return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face, converted));
   }

   public static PlayerInteractEvent.LeftClickBlock onClientMineHold(Player player, BlockPos pos, net.minecraft.core.Direction face) {
      return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face, PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD));
   }

   public static PlayerInteractEvent.RightClickBlock onRightClickBlock(Player player, InteractionHand hand, BlockPos pos, net.minecraft.world.phys.BlockHitResult hit) {
      return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, pos, hit));
   }

   public static boolean isLivingOnLadder(BlockState state, Level level, BlockPos pos, LivingEntity entity) {
      return ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)state).isLadder(level, pos, entity);
   }

    public static boolean canCropGrow(Level level, BlockPos pos, BlockState state, boolean def) {
        var ev = new CropGrowEvent.Pre(level, pos, state);
        NeoForge.EVENT_BUS.post(ev);
        return (ev.getResult() == CropGrowEvent.Pre.Result.GROW || (ev.getResult() == CropGrowEvent.Pre.Result.DEFAULT && def));
    }

    public static void fireCropGrowPost(Level level, BlockPos pos, BlockState state) {
        NeoForge.EVENT_BUS.post(new CropGrowEvent.Post(level, pos, state, level.getBlockState(pos)));
    }

    public static String getDefaultCreatorModId(HolderLookup.Provider registries, ItemStack itemStack) {
        Item item = itemStack.getItem();
        ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(item);
        String modId = registryName == null ? null : registryName.getNamespace();
        if ("minecraft".equals(modId)) {
            if (itemStack.has(DataComponents.STORED_ENCHANTMENTS)) {
                Set<Holder<Enchantment>> enchantments = itemStack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).keySet();
                if (enchantments.size() == 1) {
                    Holder<Enchantment> enchantmentHolder = enchantments.iterator().next();
                    Optional<ResourceKey<Enchantment>> key = enchantmentHolder.unwrapKey();
                    if (key.isPresent()) {
                        return key.get().location().getNamespace();
                    }
                }
            } else if (item instanceof PotionItem || item instanceof TippedArrowItem) {
                PotionContents potionContents = itemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                Optional<Holder<Potion>> potionType = potionContents.potion();
                Optional<ResourceKey<Potion>> key = potionType.flatMap(Holder::unwrapKey);
                if (key.isPresent()) {
                    return key.get().location().getNamespace();
                }
            } else if (item instanceof SpawnEggItem spawnEggItem) {
                Optional<ResourceKey<EntityType<?>>> key = BuiltInRegistries.ENTITY_TYPE.getResourceKey(spawnEggItem.getType(registries, itemStack));
                if (key.isPresent()) {
                    return key.get().location().getNamespace();
                }
            }
        }
        return modId;
    }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   public static boolean canContinueUsing(ItemStack from, ItemStack to) {
      if (!from.isEmpty() && !to.isEmpty()) {
         return ((net.neoforged.neoforge.common.extensions.IItemExtension)from.getItem()).canContinueUsing(from, to);
      }
      return false;
   }

   public static boolean canEntityDestroy(ServerLevel level, BlockPos pos, LivingEntity entity) {
      if (!level.isLoaded(pos))
         return false;
      BlockState state = level.getBlockState(pos);
      return EventHooks.canEntityGrief(level, entity) && ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)state).canEntityDestroy(level, pos, entity) && EventHooks.onEntityDestroyBlock(entity, pos, state);
   }

   public static ItemStack getCraftingRemainder(ItemStack stack) {
      stack = ((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)stack).getCraftingRemainder();
      if (!stack.isEmpty() && stack.isDamageableItem() && stack.getDamageValue() > stack.getMaxDamage()) {
         EventHooks.onPlayerDestroyItem(CRAFTING_PLAYER.get(), stack, null);
         return ItemStack.EMPTY;
      }
      return stack;
   }

   public static ItemStack getProjectile(LivingEntity entity, ItemStack projectileWeaponItem, ItemStack projectile) {
      LivingGetProjectileEvent event = new LivingGetProjectileEvent(entity, projectileWeaponItem, projectile);
      NeoForge.EVENT_BUS.post(event);
      return event.getProjectileItemStack();
   }

   private static final java.util.regex.Pattern URL_PATTERN = java.util.regex.Pattern.compile(
           //         schema                          ipv4            OR        namespace                 port     path         ends
           //   |-----------------|        |-------------------------|  |-------------------------|    |---------| |--|   |---------------|
           "((?:[a-z0-9]{2,}:\\/\\/)?(?:(?:[0-9]{1,3}\\.){3}[0-9]{1,3}|(?:[-\\w_]{1,}\\.[a-z]{2,}?))(?::[0-9]{1,5})?.*?(?=[!\"\u00A7 \n]|$))",
           java.util.regex.Pattern.CASE_INSENSITIVE);

   public static Component newChatWithLinks(String string) {
      return newChatWithLinks(string, true);
   }

   public static Component newChatWithLinks(String string, boolean allowMissingHeader) {
      // Includes ipv4 and domain pattern
      // Matches an ip (xx.xxx.xx.xxx) or a domain (something.com) with or
      // without a protocol or path.
      MutableComponent ichat = null;
      Matcher matcher = URL_PATTERN.matcher(string);
      int lastEnd = 0;

      // Find all urls
      while (matcher.find()) {
         int start = matcher.start();
         int end = matcher.end();

         // Append the previous left overs.
         String part = string.substring(lastEnd, start);
         if (part.length() > 0) {
            if (ichat == null)
               ichat = Component.literal(part);
            else
               ichat.append(part);
         }
         lastEnd = end;
         String url = string.substring(start, end);
         MutableComponent link = Component.literal(url);

         try {
            // Add schema so client doesn't crash.
            if ((new URI(url)).getScheme() == null) {
               if (!allowMissingHeader) {
                  if (ichat == null)
                     ichat = Component.literal(url);
                  else
                     ichat.append(url);
                  continue;
               }
               url = "http://" + url;
            }
         } catch (URISyntaxException e) {
            // Bad syntax bail out!
            if (ichat == null)
               ichat = Component.literal(url);
            else
               ichat.append(url);
            continue;
         }

         // Set the click event and append the link.
         ClickEvent click = new ClickEvent(ClickEvent.Action.OPEN_URL, url);
         link.setStyle(link.getStyle().withClickEvent(click).withUnderlined(true).withColor(TextColor.fromLegacyFormat(ChatFormatting.BLUE)));
         if (ichat == null)
            ichat = Component.literal("");
         ichat.append(link);
      }

      // Append the rest of the message.
      String end = string.substring(lastEnd);
      if (ichat == null)
         ichat = Component.literal(end);
      else if (end.length() > 0)
         ichat.append(Component.literal(string.substring(lastEnd)));
      return ichat;
   }

   @Nullable
   public static InteractionResult onItemRightClick(Player player, InteractionHand hand) {
      PlayerInteractEvent.RightClickItem evt = new PlayerInteractEvent.RightClickItem(player, hand);
      NeoForge.EVENT_BUS.post(evt);
      return evt.isCanceled() ? evt.getCancellationResult() : null;
   }

   public static boolean onItemStackedOn(ItemStack carriedItem, ItemStack stackedOnItem, Slot slot, ClickAction action, Player player, SlotAccess carriedSlotAccess) {
      return NeoForge.EVENT_BUS.post(new ItemStackedOnOtherEvent(carriedItem, stackedOnItem, slot, action, player, carriedSlotAccess)).isCanceled();
   }

   public static void onLivingJump(LivingEntity entity) {
      NeoForge.EVENT_BUS.post(new LivingEvent.LivingJumpEvent(entity));
   }

   public static LivingKnockBackEvent onLivingKnockBack(LivingEntity target, float strength, double ratioX, double ratioZ) {
      LivingKnockBackEvent event = new LivingKnockBackEvent(target, strength, ratioX, ratioZ);
      NeoForge.EVENT_BUS.post(event);
      return event;
   }

   @Nullable
   public static <T> RegistryLookup<T> resolveLookup(ResourceKey<? extends Registry<T>> key) {
      MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
      if (server != null) {
         return server.registryAccess().lookup(key).orElse(null);
      } else if (FMLEnvironment.dist.isClient()) {
         return ClientHooks.resolveLookup(key);
      }
      return null;
   }

    // ---- do NeoForge 21.4 (LGPL 2.1), sem alteracoes de comportamento

    public static void handleBlockDrops(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, List<ItemEntity> drops, @Nullable Entity breaker, ItemStack tool) {
        BlockDropsEvent event = new BlockDropsEvent(level, pos, state, blockEntity, drops, breaker, tool);
        NeoForge.EVENT_BUS.post(event);
        if (!event.isCanceled()) {
            for (ItemEntity entity : event.getDrops()) {
                level.addFreshEntity(entity);
            }
            // Always pass false for the dropXP (last) param to spawnAfterBreak since we handle XP.
            state.spawnAfterBreak((ServerLevel) level, pos, tool, false);
            if (event.getDroppedExperience() > 0) {
                state.getBlock().popExperience(level, pos, event.getDroppedExperience());
            }
        }
    }

    public static boolean shouldSuppressEnderManAnger(EnderMan enderMan, Player player) {
        return NeoForge.EVENT_BUS.post(new EnderManAngerEvent(enderMan, player)).isCanceled();
    }

    public static boolean canMobEffectBeApplied(LivingEntity entity, MobEffectInstance effect) {
        var event = new MobEffectEvent.Applicable(entity, effect);
        return NeoForge.EVENT_BUS.post(event).getApplicationResult();
    }

    public static LivingSwapItemsEvent.Hands onLivingSwapHandItems(LivingEntity livingEntity) {
        LivingSwapItemsEvent.Hands event = new LivingSwapItemsEvent.Hands(livingEntity);
        NeoForge.EVENT_BUS.post(event);
        return event;
    }

    public static boolean onLivingUseTotem(LivingEntity entity, DamageSource damageSource, ItemStack totem, InteractionHand hand) {
        return !NeoForge.EVENT_BUS.post(new LivingUseTotemEvent(entity, damageSource, totem, hand)).isCanceled();
    }

    public static void onLivingBreathe(LivingEntity entity, int consumeAirAmount, int refillAirAmount) {
        // Check things that vanilla considers to be air - these will cause the air supply to be increased.
        boolean isAir = ((net.neoforged.neoforge.common.extensions.IEntityExtension) entity).getEyeInFluidType().isAir() || entity.level().getBlockState(BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ())).is(Blocks.BUBBLE_COLUMN);
        boolean canBreathe = isAir;
        // The following effects cause the entity to not drown, but do not cause the air supply to be increased.
        if (!isAir && (MobEffectUtil.hasWaterBreathing(entity) || !((net.neoforged.neoforge.common.extensions.ILivingEntityExtension) entity).canDrownInFluidType(((net.neoforged.neoforge.common.extensions.IEntityExtension) entity).getEyeInFluidType()) || (entity instanceof Player player && player.getAbilities().invulnerable))) {
            canBreathe = true;
            refillAirAmount = 0;
        }
        LivingBreatheEvent breatheEvent = new LivingBreatheEvent(entity, canBreathe, consumeAirAmount, refillAirAmount);
        NeoForge.EVENT_BUS.post(breatheEvent);
        if (breatheEvent.canBreathe()) {
            entity.setAirSupply(Math.min(entity.getAirSupply() + breatheEvent.getRefillAirAmount(), entity.getMaxAirSupply()));
        } else {
            entity.setAirSupply(entity.getAirSupply() - breatheEvent.getConsumeAirAmount());
        }

        if (entity.getAirSupply() <= 0) {
            LivingDrownEvent drownEvent = new LivingDrownEvent(entity);
            if (!NeoForge.EVENT_BUS.post(drownEvent).isCanceled() && drownEvent.isDrowning()) {
                entity.setAirSupply(0);
                Vec3 vec3 = entity.getDeltaMovement();

                for (int i = 0; i < drownEvent.getBubbleCount(); ++i) {
                    double d2 = entity.getRandom().nextDouble() - entity.getRandom().nextDouble();
                    double d3 = entity.getRandom().nextDouble() - entity.getRandom().nextDouble();
                    double d4 = entity.getRandom().nextDouble() - entity.getRandom().nextDouble();
                    entity.level().addParticle(ParticleTypes.BUBBLE, entity.getX() + d2, entity.getY() + d3, entity.getZ() + d4, vec3.x, vec3.y, vec3.z);
                }

                if (drownEvent.getDamageAmount() > 0) entity.hurt(entity.damageSources().drown(), drownEvent.getDamageAmount());
            }
        }

        if (!isAir && !entity.level().isClientSide && entity.isPassenger() && entity.getVehicle() != null && !((net.neoforged.neoforge.common.extensions.IEntityExtension) entity.getVehicle()).canBeRiddenUnderFluidType(((net.neoforged.neoforge.common.extensions.IEntityExtension) entity).getEyeInFluidType(), entity)) {
            entity.stopRiding();
        }
    }

    public static void onArmorHurt(DamageSource source, EquipmentSlot[] slots, float damage, LivingEntity armoredEntity) {
        EnumMap<EquipmentSlot, ArmorHurtEvent.ArmorEntry> armorMap = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : slots) {
            ItemStack armorPiece = armoredEntity.getItemBySlot(slot);
            if (armorPiece.isEmpty()) continue;
            Equippable equippable = armorPiece.get(DataComponents.EQUIPPABLE);
            float damageAfterFireResist = (equippable != null && equippable.damageOnHurt() && armorPiece.isDamageableItem() && armorPiece.canBeHurtBy(source)) ? damage : 0;
            armorMap.put(slot, new ArmorHurtEvent.ArmorEntry(armorPiece, damageAfterFireResist));
        }

        ArmorHurtEvent event = NeoForge.EVENT_BUS.post(new ArmorHurtEvent(armorMap, armoredEntity));
        if (event.isCanceled()) return;
        event.getArmorMap().forEach((slot, entry) -> entry.armorItemStack.hurtAndBreak((int) entry.newDamage, armoredEntity, slot));
    }

    public static boolean onTravelToDimension(Entity entity, ResourceKey<Level> dimension) {
        EntityTravelToDimensionEvent event = new EntityTravelToDimensionEvent(entity, dimension);
        NeoForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }

    public static void onEntityEnterSection(Entity entity, long packedOldPos, long packedNewPos) {
        NeoForge.EVENT_BUS.post(new EntityEvent.EnteringSection(entity, packedOldPos, packedNewPos));
    }

    public static boolean onVanillaGameEvent(Level level, Holder<GameEvent> vanillaEvent, Vec3 pos, GameEvent.Context context) {
        return !NeoForge.EVENT_BUS.post(new VanillaGameEvent(level, vanillaEvent, pos, context)).isCanceled();
    }

    public static boolean onGrindstoneTake(Container inputSlots, ContainerLevelAccess access, Function<Level, Integer> xpFunction) {
        access.execute((l, p) -> {
            int xp = xpFunction.apply(l);
            GrindstoneEvent.OnTakeItem e = new GrindstoneEvent.OnTakeItem(inputSlots.getItem(0), inputSlots.getItem(1), xp);
            if (NeoForge.EVENT_BUS.post(e).isCanceled()) {
                return;
            }
            if (l instanceof ServerLevel) {
                ExperienceOrb.award((ServerLevel) l, Vec3.atCenterOf(p), e.getXp());
            }
            l.levelEvent(1042, p, 0);
            inputSlots.setItem(0, e.getNewTopItem());
            inputSlots.setItem(1, e.getNewBottomItem());
            inputSlots.setChanged();
        });
        return true;
    }

    public static int onGrindstoneChange(ItemStack top, ItemStack bottom, Container outputSlot, int xp) {
        GrindstoneEvent.OnPlaceItem e = new GrindstoneEvent.OnPlaceItem(top, bottom, xp);
        if (NeoForge.EVENT_BUS.post(e).isCanceled()) {
            outputSlot.setItem(0, ItemStack.EMPTY);
            return -1;
        }
        if (e.getOutput().isEmpty())
            return Integer.MIN_VALUE;

        outputSlot.setItem(0, e.getOutput());
        return e.getXp();
    }

    public static void onDifficultyChange(Difficulty difficulty, Difficulty oldDifficulty) {
        NeoForge.EVENT_BUS.post(new DifficultyChangeEvent(difficulty, oldDifficulty));
    }

    public static void onPlayerEnchantItem(Player player, ItemStack stack, List<EnchantmentInstance> instances) {
        NeoForge.EVENT_BUS.post(new PlayerEnchantItemEvent(player, stack, instances));
    }

    public static CriticalHitEvent fireCriticalHit(Player player, Entity target, boolean vanillaCritical, float damageModifier) {
        return NeoForge.EVENT_BUS.post(new CriticalHitEvent(player, target, damageModifier, vanillaCritical));
    }

    public static SweepAttackEvent fireSweepAttack(Player player, Entity target, boolean isVanillaSweep) {
        return NeoForge.EVENT_BUS.post(new SweepAttackEvent(player, target, isVanillaSweep));
    }

    public static int onNoteChange(Level level, BlockPos pos, BlockState state, int old, int _new) {
        NoteBlockEvent.Change event = new NoteBlockEvent.Change(level, pos, state, old, _new);
        if (NeoForge.EVENT_BUS.post(event).isCanceled())
            return -1;
        return event.getVanillaNoteId();
    }

    public static boolean onFarmlandTrample(ServerLevel level, BlockPos pos, BlockState state, float fallDistance, Entity entity) {
        if (((net.neoforged.neoforge.common.extensions.IEntityExtension) entity).canTrample(level, state, pos, fallDistance)) {
            BlockEvent.FarmlandTrampleEvent event = new BlockEvent.FarmlandTrampleEvent(level, pos, state, fallDistance, entity);
            NeoForge.EVENT_BUS.post(event);
            return !event.isCanceled();
        }
        return false;
    }

    public static float onAnvilRepair(Player player, ItemStack output, ItemStack left, ItemStack right) {
        AnvilRepairEvent e = new AnvilRepairEvent(player, left, right, output);
        NeoForge.EVENT_BUS.post(e);
        return e.getBreakChance();
    }

    @Nullable
    public static GameType onChangeGameType(Player player, GameType currentGameType, GameType newGameType) {
        if (currentGameType != newGameType) {
            PlayerEvent.PlayerChangeGameModeEvent evt = new PlayerEvent.PlayerChangeGameModeEvent(player, currentGameType, newGameType);
            NeoForge.EVENT_BUS.post(evt);
            return evt.isCanceled() ? null : evt.getNewGameMode();
        }
        return newGameType;
    }

    public static void onEmptyClick(Player player, InteractionHand hand) {
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickEmpty(player, hand));
    }

    public static void onEmptyLeftClick(Player player) {
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickEmpty(player));
    }

    private static net.minecraft.nbt.ListTag modList;
    private static final net.neoforged.neoforge.common.util.Lazy<java.util.Map<String, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion>> FORGE_CONVERSION_MAP = net.neoforged.neoforge.common.util.Lazy.of(() -> {
        java.util.Map<String, net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion> map = new java.util.HashMap<>();
        NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.RegisterStructureConversionsEvent(map));
        return java.util.Map.copyOf(map);
    });

    public static void readAdditionalLevelSaveData(net.minecraft.nbt.CompoundTag rootTag, net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory levelDirectory) {
        net.minecraft.nbt.CompoundTag tag = rootTag.getCompound("fml");
        if (tag.contains("LoadingModList")) {
            net.minecraft.nbt.ListTag modList = tag.getList("LoadingModList", net.minecraft.nbt.Tag.TAG_COMPOUND);
            java.util.Map<String, org.apache.maven.artifact.versioning.ArtifactVersion> mismatchedVersions = new java.util.HashMap<>(modList.size());
            java.util.Map<String, org.apache.maven.artifact.versioning.ArtifactVersion> missingVersions = new java.util.HashMap<>(modList.size());
            for (int i = 0; i < modList.size(); i++) {
                net.minecraft.nbt.CompoundTag mod = modList.getCompound(i);
                String modId = mod.getString("ModId");
                if (java.util.Objects.equals("minecraft", modId)) {
                    continue;
                }

                String modVersion = mod.getString("ModVersion");
                final var previousVersion = new org.apache.maven.artifact.versioning.DefaultArtifactVersion(modVersion);
                net.neoforged.fml.ModList.get().getModContainerById(modId).ifPresentOrElse(container -> {
                    final var loadingVersion = container.getModInfo().getVersion();
                    if (!loadingVersion.equals(previousVersion)) {
                        // Enqueue mismatched versions for bulk event
                        mismatchedVersions.put(modId, previousVersion);
                    }
                }, () -> missingVersions.put(modId, previousVersion));
            }

            final var mismatchEvent = new net.neoforged.neoforge.event.ModMismatchEvent(levelDirectory, mismatchedVersions, missingVersions);
            net.neoforged.fml.ModLoader.postEvent(mismatchEvent);

            StringBuilder resolved = new StringBuilder("The following mods have version differences that were marked resolved:");
            StringBuilder unresolved = new StringBuilder("The following mods have version differences that were not resolved:");

            // For mods that were marked resolved, log the version resolution and the mod that resolved the mismatch
            mismatchEvent.getResolved().forEachOrdered((res) -> {
                final var modid = res.modid();
                final var diff = res.versionDifference();
                if (res.wasSelfResolved()) {
                    resolved.append(System.lineSeparator())
                            .append(diff.isMissing()
                                    ? "%s (version %s -> MISSING, self-resolved)".formatted(modid, diff.oldVersion())
                                    : "%s (version %s -> %s, self-resolved)".formatted(modid, diff.oldVersion(), diff.newVersion()));
                } else {
                    final var resolver = res.resolver().getModId();
                    resolved.append(System.lineSeparator())
                            .append(diff.isMissing()
                                    ? "%s (version %s -> MISSING, resolved by %s)".formatted(modid, diff.oldVersion(), resolver)
                                    : "%s (version %s -> %s, resolved by %s)".formatted(modid, diff.oldVersion(), diff.newVersion(), resolver));
                }
            });

            // For mods that did not specify handling, show a warning to users that errors may occur
            mismatchEvent.getUnresolved().forEachOrdered((unres) -> {
                final var modid = unres.modid();
                final var diff = unres.versionDifference();
                unresolved.append(System.lineSeparator())
                        .append(diff.isMissing()
                                ? "%s (version %s -> MISSING)".formatted(modid, diff.oldVersion())
                                : "%s (version %s -> %s)".formatted(modid, diff.oldVersion(), diff.newVersion()));
            });

            if (mismatchEvent.anyResolved()) {
                resolved.append(System.lineSeparator()).append("Things may not work well.");
                dev.neobridge.NeoBridge.LOG.debug(resolved.toString());
            }

            if (mismatchEvent.anyUnresolved()) {
                unresolved.append(System.lineSeparator()).append("Things may not work well.");
                dev.neobridge.NeoBridge.LOG.warn(unresolved.toString());
            }
        }
    }

    public static void writeAdditionalLevelSaveData(net.minecraft.nbt.CompoundTag levelTag) {
        if (modList == null) {
            var mods = net.neoforged.fml.ModList.get().getMods();
            var modListTag = new net.minecraft.nbt.ListTag();
            mods.forEach(mi -> {
                final net.minecraft.nbt.CompoundTag mod = new net.minecraft.nbt.CompoundTag();
                mod.putString("ModId", mi.getModId());
                mod.putString("ModVersion", net.neoforged.fml.i18n.MavenVersionTranslator.artifactVersionToString(mi.getVersion()));
                modListTag.add(mod);
            });
            modList = modListTag;
        }

        net.minecraft.nbt.CompoundTag fmlData = new net.minecraft.nbt.CompoundTag();
        fmlData.put("LoadingModList", modList);

        levelTag.put("fml", fmlData);
    }

    public static net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix.Conversion getStructureConversion(String originalBiome) {
        return FORGE_CONVERSION_MAP.get().get(originalBiome);
    }

    public static boolean checkStructureNamespace(String biome) {
                ResourceLocation biomeLocation = ResourceLocation.tryParse(biome);
        return biomeLocation != null && !biomeLocation.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }

    public static boolean canUseEntitySelectors(net.minecraft.commands.SharedSuggestionProvider provider) {
        return net.minecraft.commands.arguments.selector.EntitySelectorParser.allowSelectors(provider);
    }

    /** A parte do canUseEntitySelectors que o jogo nao tem; o allowSelectors e o checkPermissions chamam-na. */
    public static boolean neobridge$selectorPermission(Object provider) {
        return provider instanceof net.minecraft.commands.CommandSourceStack source && source.source instanceof net.minecraft.server.level.ServerPlayer player
            && net.neoforged.neoforge.server.permission.PermissionAPI.getPermission(player, NeoForgeMod.USE_SELECTORS_PERMISSION);
    }
}
