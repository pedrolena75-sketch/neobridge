package dev.neobridge.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ItemHooks {
   private ItemHooks() {
   }

   /** O item na mao, se reescreve este metodo do NeoForge; senao null. */
   public static IItemExtension overriding(ItemStack stack, String method) {
      return !stack.isEmpty() && Overrides.has(stack.getItem(), method) ? (IItemExtension)(Object)stack.getItem() : null;
   }

   /** Clicar num bloco: o item responde antes do bloco (chaves inglesas, configuradores). PASS deixa seguir. */
   public static InteractionResult useFirst(Player player, InteractionHand hand, BlockHitResult hit) {
      ItemStack stack = player.getItemInHand(hand);
      IItemExtension item = overriding(stack, "onItemUseFirst");
      if (item == null
         || !player.getAbilities().mayBuild && !stack.canPlaceOnBlockInAdventureMode(new BlockInWorld(player.level(), hit.getBlockPos(), false))) {
         return InteractionResult.PASS;
      }

      InteractionResult result = item.onItemUseFirst(stack, new UseOnContext(player, hand, hit));
      if (result.indicateItemUse()) {
         player.awardStat(Stats.ITEM_USED.get((net.minecraft.world.item.Item)(Object)item));
      }

      return result;
   }

   /** Agachado com um item que deixa usar o bloco na mesma. */
   public static boolean sneakBypasses(Player player, BlockHitResult hit) {
      return bypasses(player.getMainHandItem(), player, hit) && bypasses(player.getOffhandItem(), player, hit);
   }

   private static boolean bypasses(ItemStack stack, Player player, BlockHitResult hit) {
      IItemExtension item = overriding(stack, "doesSneakBypassUse");
      return stack.isEmpty() || item != null && item.doesSneakBypassUse(stack, player.level(), hit.getBlockPos(), player);
   }

   /** Encantamentos que o item da sem os ter escritos (modulos do Mekanism). */
   public static ItemEnchantments enchantments(ItemStack stack, ItemEnchantments written) {
      IItemExtension item = overriding(stack, "getAllEnchantments");
      var server = ServerLifecycleHooks.getCurrentServer();
      if (item == null || server == null) {
         return written;
      }

      HolderLookup.RegistryLookup<Enchantment> lookup = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      return item.getAllEnchantments(stack, lookup);
   }
}
