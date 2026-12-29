package dev.neobridge.compat.client;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import net.neoforged.neoforge.client.GlStateBackup;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.system.MemoryStack;

/** RenderSystem.backupGlState/restoreGlState do NeoForge; o estado pergunta-se ao OpenGL, que o do GlStateManager e privado. */
public final class GlState {
   private GlState() {
   }

   public static void backup(GlStateBackup s) {
      s.blendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
      s.blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
      s.blendDestRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
      s.blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
      s.blendDestAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
      s.depthEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
      s.depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
      s.depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
      s.cullEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
      s.polyOffsetFillEnabled = GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL);
      s.polyOffsetFactor = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_FACTOR);
      s.polyOffsetUnits = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_UNITS);
      s.colorLogicEnabled = GL11.glIsEnabled(GL11.GL_COLOR_LOGIC_OP);
      s.colorLogicOp = GL11.glGetInteger(GL11.GL_LOGIC_OP_MODE);
      s.stencilFuncFunc = GL11.glGetInteger(GL11.GL_STENCIL_FUNC);
      s.stencilFuncRef = GL11.glGetInteger(GL11.GL_STENCIL_REF);
      s.stencilFuncMask = GL11.glGetInteger(GL11.GL_STENCIL_VALUE_MASK);
      s.stencilMask = GL11.glGetInteger(GL11.GL_STENCIL_WRITEMASK);
      s.stencilFail = GL11.glGetInteger(GL11.GL_STENCIL_FAIL);
      s.stencilZFail = GL11.glGetInteger(GL11.GL_STENCIL_PASS_DEPTH_FAIL);
      s.stencilZPass = GL11.glGetInteger(GL11.GL_STENCIL_PASS_DEPTH_PASS);
      s.scissorEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

      try (MemoryStack stack = MemoryStack.stackPush()) {
         ByteBuffer mask = stack.malloc(4);
         GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK, mask);
         s.colorMaskRed = mask.get(0) != 0;
         s.colorMaskGreen = mask.get(1) != 0;
         s.colorMaskBlue = mask.get(2) != 0;
         s.colorMaskAlpha = mask.get(3) != 0;
      }
   }

   public static void restore(GlStateBackup s) {
      set(s.blendEnabled, GlStateManager::_enableBlend, GlStateManager::_disableBlend);
      GlStateManager._blendFuncSeparate(s.blendSrcRgb, s.blendDestRgb, s.blendSrcAlpha, s.blendDestAlpha);
      set(s.depthEnabled, GlStateManager::_enableDepthTest, GlStateManager::_disableDepthTest);
      GlStateManager._depthMask(s.depthMask);
      GlStateManager._depthFunc(s.depthFunc);
      set(s.cullEnabled, GlStateManager::_enableCull, GlStateManager::_disableCull);
      set(s.polyOffsetFillEnabled, GlStateManager::_enablePolygonOffset, GlStateManager::_disablePolygonOffset);
      GlStateManager._polygonOffset(s.polyOffsetFactor, s.polyOffsetUnits);
      set(s.colorLogicEnabled, GlStateManager::_enableColorLogicOp, GlStateManager::_disableColorLogicOp);
      GlStateManager._logicOp(s.colorLogicOp);
      GlStateManager._stencilFunc(s.stencilFuncFunc, s.stencilFuncRef, s.stencilFuncMask);
      GlStateManager._stencilMask(s.stencilMask);
      GlStateManager._stencilOp(s.stencilFail, s.stencilZFail, s.stencilZPass);
      set(s.scissorEnabled, GlStateManager::_enableScissorTest, GlStateManager::_disableScissorTest);
      GlStateManager._colorMask(s.colorMaskRed, s.colorMaskGreen, s.colorMaskBlue, s.colorMaskAlpha);
   }

   private static void set(boolean on, Runnable enable, Runnable disable) {
      (on ? enable : disable).run();
   }
}
