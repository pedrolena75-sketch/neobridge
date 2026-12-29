package dev.neobridge.mixin.ext.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.world.MenuProvider;
import net.neoforged.neoforge.client.extensions.IAbstractWidgetExtension;
import net.neoforged.neoforge.client.extensions.IDimensionSpecialEffectsExtension;
import net.neoforged.neoforge.client.extensions.IFontExtension;
import net.neoforged.neoforge.client.extensions.IGuiGraphicsExtension;
import net.neoforged.neoforge.client.extensions.IMenuProviderExtension;
import net.neoforged.neoforge.client.extensions.IMinecraftExtension;
import net.neoforged.neoforge.client.extensions.IModelBakerExtension;
import net.neoforged.neoforge.client.extensions.IPoseStackExtension;
import net.neoforged.neoforge.client.extensions.IVertexConsumerExtension;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Liga as interfaces de extensao do NeoForge as classes do jogo (injected-interfaces.json do NeoForge). Sem isto os
 * mods que as usam pelo nome davam IncompatibleClassChangeError, e as chamadas aos metodos delas caiam no valor seguro.
 */
public final class ClientInterfaceMixins {
   private ClientInterfaceMixins() {
   }

   @Mixin(PoseStack.class)
   public abstract static class $PoseStack implements IPoseStackExtension {
   }

   @Mixin(VertexConsumer.class)
   public interface $VertexConsumer extends IVertexConsumerExtension {
      // a vanilla ilumina cada face pela direcao mais proxima; numa face rodada (as plantas em cruz) isso da outra luz
      @org.spongepowered.asm.mixin.injection.Inject(
         method = "putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;[FFFFF[IIZ)V",
         at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE", target = "Lorg/joml/Matrix4f;transformPosition(FFFLorg/joml/Vector3f;)Lorg/joml/Vector3f;", remap = false)
      )
      private void neobridge$bakedNormal(
         org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci,
         @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) PoseStack.Pose pose,
         @com.llamalad7.mixinextras.sugar.Local org.joml.Vector3f normal,
         @com.llamalad7.mixinextras.sugar.Local java.nio.ByteBuffer vertex
      ) {
         this.applyBakedNormals(normal, vertex, pose.normal());
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class $Minecraft implements IMinecraftExtension {
   }

   @Mixin(Font.class)
   public abstract static class $Font implements IFontExtension {
      public Font self() {
         return (Font)(Object)this;
      }
   }

   @Mixin(GuiGraphics.class)
   public abstract static class $GuiGraphics implements IGuiGraphicsExtension {
   }

   @Mixin(AbstractWidget.class)
   public abstract static class $AbstractWidget implements IAbstractWidgetExtension {
   }

   @Mixin(DimensionSpecialEffects.class)
   public abstract static class $DimensionSpecialEffects implements IDimensionSpecialEffectsExtension {
   }

   @Mixin(net.minecraft.client.resources.model.UnbakedModel.class)
   public interface $UnbakedModel extends net.neoforged.neoforge.client.extensions.IUnbakedModelExtension {
   }

   @Mixin(ModelBaker.class)
   public interface $ModelBaker extends IModelBakerExtension {
   }

   @Mixin(net.minecraft.client.renderer.blockentity.BlockEntityRenderer.class)
   public interface $BlockEntityRenderer<T extends net.minecraft.world.level.block.entity.BlockEntity>
      extends net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension<T> {
   }

   @Mixin(MenuProvider.class)
   public interface $MenuProvider extends IMenuProviderExtension {
   }
}
