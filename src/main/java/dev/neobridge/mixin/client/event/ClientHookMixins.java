package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.neobridge.bridge.BlockClicks;
import dev.neobridge.compat.ItemHooks;
import dev.neobridge.compat.Overrides;
import dev.neobridge.compat.client.ModelExt;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.extensions.IAbstractWidgetExtension;
import net.neoforged.neoforge.client.extensions.IDimensionSpecialEffectsExtension;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A metade do cliente do ItemHookMixins e do BlockHookMixins: so muda alguma coisa se um mod reescrever o metodo. */
public final class ClientHookMixins {
   private ClientHookMixins() {
   }

   @Mixin(MultiPlayerGameMode.class)
   public abstract static class GameMode {
      @Shadow
      @Final
      private Minecraft minecraft;
      @Shadow
      private BlockPos destroyBlockPos;
      @Shadow
      private ItemStack destroyingItem;

      @Inject(
         method = "performUseItemOn",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", ordinal = 0),
         cancellable = true
      )
      private void neobridge$itemFirst(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
         InteractionResult result = BlockClicks.itemDenied(hit) ? InteractionResult.PASS : ItemHooks.useFirst(player, hand, hit);
         if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
         }
      }

      @ModifyExpressionValue(
         method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSecondaryUseActive()Z")
      )
      private boolean neobridge$sneak(boolean sneaking, @Local(argsOnly = true) LocalPlayer player, @Local(argsOnly = true) BlockHitResult hit) {
         return sneaking && !ItemHooks.sneakBypasses(player, hit);
      }

      @ModifyVariable(method = "performUseItemOn", at = @At("STORE"), index = 7)
      private boolean neobridge$skipBlock(boolean skip, @Local(argsOnly = true) BlockHitResult hit) {
         return BlockClicks.skipBlock(skip, hit);
      }

      @ModifyExpressionValue(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 2))
      private boolean neobridge$skipItem(boolean empty, @Local(argsOnly = true) BlockHitResult hit) {
         return empty || BlockClicks.itemDenied(hit);
      }

      @WrapOperation(
         method = "destroyBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
      )
      private boolean neobridge$byPlayer(Level level, BlockPos pos, BlockState replacement, int flags, Operation<Boolean> original) {
         BlockState state = level.getBlockState(pos);
         return Overrides.has(state.getBlock(), "onDestroyedByPlayer")
            ? ((IBlockExtension)state.getBlock()).onDestroyedByPlayer(state, level, pos, this.minecraft.player, false, level.getFluidState(pos))
            : original.call(level, pos, replacement, flags);
      }

      @Inject(method = "sameDestroyTarget", at = @At("HEAD"), cancellable = true)
      private void neobridge$sameItem(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
         IItemExtension item = ItemHooks.overriding(this.destroyingItem, "shouldCauseBlockBreakReset");
         if (item != null) {
            cir.setReturnValue(
               pos.equals(this.destroyBlockPos) && !item.shouldCauseBlockBreakReset(this.destroyingItem, this.minecraft.player.getMainHandItem())
            );
         }
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class Pick {
      @Shadow
      public HitResult hitResult;
      @Shadow
      public LocalPlayer player;
      @Shadow
      public ClientLevel level;

      @WrapOperation(
         method = "pickBlock",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getCloneItemStack(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;"
         )
      )
      private ItemStack neobridge$block(Block block, LevelReader level, BlockPos pos, BlockState state, Operation<ItemStack> original) {
         return Overrides.has(block, "getCloneItemStack")
            ? ((IBlockExtension)block).getCloneItemStack(state, this.hitResult, level, pos, this.player)
            : original.call(block, level, pos, state);
      }

      @WrapOperation(
         method = "pickBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPickResult()Lnet/minecraft/world/item/ItemStack;")
      )
      private ItemStack neobridge$entity(Entity entity, Operation<ItemStack> original) {
         return Overrides.has(entity, "getPickedResult") ? ((IEntityExtension)entity).getPickedResult(this.hitResult) : original.call(entity);
      }

      @WrapOperation(
         method = "continueAttack",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/ParticleEngine;crack(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)V"
         )
      )
      private void neobridge$hitEffects(ParticleEngine engine, BlockPos pos, Direction side, Operation<Void> original) {
         BlockState state = this.level.getBlockState(pos);
         if (!IClientBlockExtensions.of(state).addHitEffects(state, this.level, this.hitResult, engine)) {
            original.call(engine, pos, side);
         }
      }
   }

   @Mixin(ParticleEngine.class)
   public abstract static class Particles {
      @Shadow
      protected ClientLevel level;

      @Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
      private void neobridge$destroyEffects(BlockPos pos, BlockState state, CallbackInfo ci) {
         if (!state.isAir() && IClientBlockExtensions.of(state).addDestroyEffects(state, this.level, pos, (ParticleEngine)(Object)this)) {
            ci.cancel();
         }
      }
   }

   /** Os botoes dos mods que querem saber com que tecla do rato foram carregados (configuracao de lados do Mekanism). */
   @Mixin(AbstractWidget.class)
   public abstract static class Clicked {
      @WrapOperation(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractWidget;onClick(DD)V"))
      private void neobridge$button(AbstractWidget widget, double x, double y, Operation<Void> original, @Local(argsOnly = true) int button) {
         if (Overrides.has(widget, "onClick")) {
            ((IAbstractWidgetExtension)widget).onClick(x, y, button);
         } else {
            original.call(widget, x, y);
         }
      }
   }

   /** Dados de um bloco que o servidor manda sozinhos. */
   @Mixin(ClientPacketListener.class)
   public abstract static class BlockData {
      @WrapOperation(method = "method_38542", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;isEmpty()Z"))
      private boolean neobridge$data(
         CompoundTag tag, Operation<Boolean> original,
         @Local(argsOnly = true) ClientboundBlockEntityDataPacket packet, @Local(argsOnly = true) BlockEntity blockEntity
      ) {
         if (!Overrides.has(blockEntity, "onDataPacket")) {
            return original.call(tag);
         }

         ClientPacketListener self = (ClientPacketListener)(Object)this;
         ((IBlockEntityExtension)blockEntity).onDataPacket(self.getConnection(), packet, self.registryAccess());
         return true;
      }
   }

   /**
    * O renderArmorPiece do NeoForge recebe tambem a pose, e e nele que os mods entram (as armaduras de netherite do
    * Create). Prioridade baixa: o Mixin so deixa os mixins dos mods entrar num metodo ja posto por outro menos prioritario.
    */
   @Mixin(value = HumanoidArmorLayer.class, priority = 900)
   public abstract static class ArmorPiece {
      @Unique
      private Operation<Void> neobridge$piece;

      protected void neobridge$renderArmorPiece(
         PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model,
         float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch
      ) {
         // o item e lido aqui so para os mods: e nesta chamada que o Create entra, com o item como variavel local
         ItemStack stack = entity.getItemBySlot(slot);
         Item item = stack.getItem();
         this.neobridge$piece.call(this, poseStack, buffers, entity, slot, light, model);
      }

      @WrapOperation(
         method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V")
      )
      private void neobridge$withPose(
         HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> model,
         Operation<Void> original,
         @Local(argsOnly = true, ordinal = 0) float limbSwing, @Local(argsOnly = true, ordinal = 1) float limbSwingAmount, @Local(argsOnly = true, ordinal = 2) float partialTick,
         @Local(argsOnly = true, ordinal = 3) float age, @Local(argsOnly = true, ordinal = 4) float yaw, @Local(argsOnly = true, ordinal = 5) float pitch
      ) {
         this.neobridge$piece = original;
         this.neobridge$renderArmorPiece(poseStack, buffers, entity, slot, light, model, limbSwing, limbSwingAmount, partialTick, age, yaw, pitch);
      }
   }

   /** Asas de mods: uma camada que herda da do elitro e diz quando se desenha e com que textura. */
   @Mixin(value = ElytraLayer.class, priority = 900)
   public abstract static class Elytra {
      @Shadow
      @Final
      private static ResourceLocation WINGS_LOCATION;

      public boolean shouldRender(ItemStack stack, LivingEntity entity) {
         return stack.is(Items.ELYTRA);
      }

      public ResourceLocation getElytraTexture(ItemStack stack, LivingEntity entity) {
         return WINGS_LOCATION;
      }

      @WrapOperation(
         method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
      )
      private boolean neobridge$should(ItemStack stack, Item item, Operation<Boolean> original, @Local(argsOnly = true) LivingEntity entity) {
         boolean asked = this.shouldRender(stack, entity);
         boolean vanilla = original.call(stack, item);
         return asked == stack.is(Items.ELYTRA) ? vanilla : asked;
      }

      @ModifyExpressionValue(
         method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
         at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/layers/ElytraLayer;WINGS_LOCATION:Lnet/minecraft/resources/ResourceLocation;")
      )
      private ResourceLocation neobridge$texture(ResourceLocation original, @Local(argsOnly = true) LivingEntity entity, @Local ItemStack stack) {
         ResourceLocation asked = this.getElytraTexture(stack, entity);
         return asked == null || asked == WINGS_LOCATION ? original : asked;
      }
   }

   /** Armaduras com modelo proprio: o vanilla so sabe desenhar o modelo dele com a textura do material. */
   @Mixin(HumanoidArmorLayer.class)
   public abstract static class Armor {
      private static final String PIECE =
         "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V";
      @Shadow
      @Final
      private TextureAtlas armorTrimAtlas;
      @Unique
      private final float[] neobridge$pose = new float[6];
      /** O modelo do mod para a peca que esta a ser desenhada, ou null se for o do vanilla. */
      @Unique
      private Model neobridge$model;

      @Inject(
         method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
         at = @At("HEAD")
      )
      private void neobridge$pose(
         PoseStack poseStack, MultiBufferSource buffers, int light, LivingEntity entity,
         float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch, CallbackInfo ci
      ) {
         float[] pose = this.neobridge$pose;
         pose[0] = limbSwing;
         pose[1] = limbSwingAmount;
         pose[2] = partialTick;
         pose[3] = age;
         pose[4] = yaw;
         pose[5] = pitch;
      }

      @WrapOperation(
         method = PIECE,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V"
         )
      )
      private void neobridge$choose(
         HumanoidArmorLayer<?, ?, ?> layer, HumanoidModel<?> model, EquipmentSlot slot, Operation<Void> original, @Local(argsOnly = true) LivingEntity entity
      ) {
         original.call(layer, model, slot);
         this.neobridge$model = null;
         ItemStack stack = entity.getItemBySlot(slot);
         IClientItemExtensions extensions = IClientItemExtensions.of(stack);
         if (extensions != IClientItemExtensions.DEFAULT) {
            Model own = extensions.getGenericArmorModel(entity, stack, slot, model);
            if (own != null && own != model) {
               float[] p = this.neobridge$pose;
               extensions.setupModelAnimations(entity, stack, slot, own, p[0], p[1], p[2], p[3], p[4], p[5]);
               this.neobridge$model = own;
            }
         }
      }

      @WrapOperation(
         method = PIECE,
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorMaterial$Layer;texture(Z)Lnet/minecraft/resources/ResourceLocation;")
      )
      private ResourceLocation neobridge$texture(
         ArmorMaterial.Layer layer, boolean inner, Operation<ResourceLocation> original,
         @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) EquipmentSlot slot
      ) {
         ItemStack stack = entity.getItemBySlot(slot);
         IItemExtension item = ItemHooks.overriding(stack, "getArmorTexture");
         ResourceLocation own = item == null ? null : item.getArmorTexture(stack, entity, slot, layer, inner);
         return own != null ? own : original.call(layer, inner);
      }

      @WrapOperation(
         method = PIECE,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/HumanoidModel;ILnet/minecraft/resources/ResourceLocation;)V"
         )
      )
      private void neobridge$draw(
         HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack, MultiBufferSource buffers, int light, HumanoidModel<?> model, int color,
         ResourceLocation texture, Operation<Void> original,
         @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) EquipmentSlot slot, @Local ArmorMaterial material, @Local ArmorMaterial.Layer part
      ) {
         ItemStack stack = entity.getItemBySlot(slot);
         IClientItemExtensions extensions = IClientItemExtensions.of(stack);
         if (extensions != IClientItemExtensions.DEFAULT) {
            color = extensions.getArmorLayerTintColor(stack, entity, part, material.layers().indexOf(part), extensions.getDefaultDyeColor(stack));
            if (color == 0) {
               return;
            }
         }

         if (this.neobridge$model == null) {
            original.call(layer, poseStack, buffers, light, model, color, texture);
         } else {
            this.neobridge$model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, color);
         }
      }

      @WrapOperation(
         method = PIECE,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderTrim(Lnet/minecraft/core/Holder;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/armortrim/ArmorTrim;Lnet/minecraft/client/model/HumanoidModel;Z)V"
         )
      )
      private void neobridge$trim(
         HumanoidArmorLayer<?, ?, ?> layer, Holder<ArmorMaterial> material, PoseStack poseStack, MultiBufferSource buffers, int light, ArmorTrim trim,
         HumanoidModel<?> model, boolean inner, Operation<Void> original
      ) {
         if (this.neobridge$model == null) {
            original.call(layer, material, poseStack, buffers, light, trim, model, inner);
         } else {
            var sprite = this.armorTrimAtlas.getSprite(inner ? trim.innerTexture(material) : trim.outerTexture(material));
            VertexConsumer buffer = sprite.wrap(buffers.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal())));
            this.neobridge$model.renderToBuffer(poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
         }
      }

      @WrapOperation(
         method = PIECE,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderGlint(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/HumanoidModel;)V"
         )
      )
      private void neobridge$glint(
         HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack, MultiBufferSource buffers, int light, HumanoidModel<?> model, Operation<Void> original
      ) {
         if (this.neobridge$model == null) {
            original.call(layer, poseStack, buffers, light, model);
         } else {
            this.neobridge$model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.armorEntityGlint()), light, OverlayTexture.NO_OVERLAY);
         }
      }
   }

   @Mixin(PlayerRenderer.class)
   public abstract static class ArmPose {
      @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
      private static void neobridge$pose(AbstractClientPlayer player, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
         ItemStack stack = player.getItemInHand(hand);
         HumanoidModel.ArmPose pose = stack.isEmpty() ? null : IClientItemExtensions.of(stack).getArmPose(player, hand, stack);
         if (pose != null) {
            cir.setReturnValue(pose);
         }
      }
   }

   @Mixin(LivingEntityRenderer.class)
   public abstract static class Riding {
      @ModifyExpressionValue(
         method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isPassenger()Z")
      )
      private boolean neobridge$standing(boolean riding, @Local(argsOnly = true) LivingEntity entity) {
         return riding && (entity.getVehicle() == null || ((IEntityExtension)entity.getVehicle()).shouldRiderSit());
      }
   }

   /** Itens desenhados em varias passagens (tanques do Mekanism, celulas do AE2). */
   @Mixin(ItemRenderer.class)
   public abstract static class Passes {
      @WrapOperation(
         method = "render",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderModelLists(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemStack;IILcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"
         )
      )
      private void neobridge$passes(
         ItemRenderer renderer, BakedModel model, ItemStack stack, int light, int overlay, PoseStack poseStack, VertexConsumer buffer,
         Operation<Void> original, @Local(argsOnly = true) MultiBufferSource buffers
      ) {
         if (!ModelExt.hasRenderPasses(model)) {
            original.call(renderer, model, stack, light, overlay, poseStack, buffer);
            return;
         }

         for (BakedModel pass : ModelExt.getRenderPasses(model, stack, true)) {
            for (RenderType type : ModelExt.getRenderTypes(pass, stack, true)) {
               original.call(renderer, pass, stack, light, overlay, poseStack, ItemRenderer.getFoilBufferDirect(buffers, type, true, stack.hasFoil()));
            }
         }
      }
   }

   @Mixin(DimensionSpecialEffects.class)
   public abstract static class Effects implements IDimensionSpecialEffectsExtension {
   }

   /** Ceu, nuvens e chuva proprios de uma dimensao (armazenamento espacial do AE2). */
   @Mixin(LevelRenderer.class)
   public abstract static class Sky {
      @Shadow
      private ClientLevel level;
      @Shadow
      private int ticks;

      @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
      private void neobridge$sky(
         Matrix4f modelView, Matrix4f projection, float partialTick, Camera camera, boolean foggy, Runnable setupFog, CallbackInfo ci
      ) {
         if (((IDimensionSpecialEffectsExtension)this.level.effects()).renderSky(
            this.level, this.ticks, partialTick, modelView, camera, projection, foggy, setupFog
         )) {
            ci.cancel();
         }
      }

      @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
      private void neobridge$clouds(
         PoseStack poseStack, Matrix4f modelView, Matrix4f projection, float partialTick, double x, double y, double z, CallbackInfo ci
      ) {
         if (((IDimensionSpecialEffectsExtension)this.level.effects()).renderClouds(
            this.level, this.ticks, partialTick, poseStack, x, y, z, modelView, projection
         )) {
            ci.cancel();
         }
      }

      @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
      private void neobridge$rain(LightTexture light, float partialTick, double x, double y, double z, CallbackInfo ci) {
         if (((IDimensionSpecialEffectsExtension)this.level.effects()).renderSnowAndRain(this.level, this.ticks, partialTick, light, x, y, z)) {
            ci.cancel();
         }
      }

      @Inject(method = "tickRain", at = @At("HEAD"), cancellable = true)
      private void neobridge$rainTick(Camera camera, CallbackInfo ci) {
         if (((IDimensionSpecialEffectsExtension)this.level.effects()).tickRain(this.level, this.ticks, camera)) {
            ci.cancel();
         }
      }
   }

   @Mixin(Gui.class)
   public abstract static class Helmet {
      @Inject(
         method = "renderCameraOverlays",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getInventory()Lnet/minecraft/world/entity/player/Inventory;", ordinal = 0)
      )
      private void neobridge$overlay(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
         LocalPlayer player = Minecraft.getInstance().player;
         ItemStack helmet = player.getInventory().getArmor(3);
         if (!helmet.isEmpty()) {
            IClientItemExtensions.of(helmet)
               .renderHelmetOverlay(helmet, player, graphics.guiWidth(), graphics.guiHeight(), delta.getGameTimeDeltaPartialTick(true));
         }
      }
   }
}
