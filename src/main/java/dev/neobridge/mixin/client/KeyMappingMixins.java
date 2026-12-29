package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.platform.InputConstants;
import dev.neobridge.NeoModManager;
import dev.neobridge.client.EarlyOptions;
import dev.neobridge.compat.KeyMappingCompat;
import java.io.File;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.extensions.IKeyMappingExtension;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyMappingLookup;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** As teclas com o que o NeoForge lhes acrescenta. */
public final class KeyMappingMixins {
   private KeyMappingMixins() {
   }
   /** O modificador (Ctrl, Shift, Alt) e o contexto que o NeoForge da a cada tecla, e varias teclas no mesmo botao. */
   @Mixin(KeyMapping.class)
   public abstract static class Keys implements IKeyMappingExtension, KeyMappingCompat.Extended {
      @Shadow
      @Final
      private static Map<String, KeyMapping> ALL;
      @Unique
      private static final KeyMappingLookup neobridge$lookup = new KeyMappingLookup();
      @Shadow
      private InputConstants.Key key;
      @Shadow
      @Final
      private InputConstants.Key defaultKey;
      @Shadow
      private int clickCount;
      @Unique
      private KeyModifier neobridge$defaultModifier = KeyModifier.NONE;
      @Unique
      private KeyModifier neobridge$modifier = KeyModifier.NONE;
      @Unique
      private IKeyConflictContext neobridge$context = KeyConflictContext.UNIVERSAL;
      /** O contexto das teclas do jogo so conta para dizer se duas se atropelam: ha mods Fabric que andam com um ecra aberto. */
      @Unique
      private IKeyConflictContext neobridge$comparedContext;

      @Inject(method = "<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V", at = @At("TAIL"))
      private void neobridge$created(CallbackInfo ci) {
         neobridge$lookup.put(this.key, (KeyMapping)(Object)this);
      }

      @Inject(method = "resetMapping", at = @At("TAIL"))
      private static void neobridge$reset(CallbackInfo ci) {
         neobridge$lookup.clear();
         ALL.values().forEach(mapping -> neobridge$lookup.put(((IKeyMappingExtension)mapping).getKey(), mapping));
      }

      @Inject(method = "click", at = @At("HEAD"), cancellable = true)
      private static void neobridge$click(InputConstants.Key pressed, CallbackInfo ci) {
         if (NeoModManager.hasMods()) {
            neobridge$lookup.getAll(pressed).forEach(mapping -> ((KeyMappingCompat.Extended)mapping).neobridge$click());
            ci.cancel();
         }
      }

      @Inject(method = "set", at = @At("HEAD"), cancellable = true)
      private static void neobridge$set(InputConstants.Key pressed, boolean down, CallbackInfo ci) {
         if (NeoModManager.hasMods()) {
            neobridge$lookup.getAll(pressed, !down).forEach(mapping -> mapping.setDown(down));
            ci.cancel();
         }
      }

      @ModifyReturnValue(method = "isDown", at = @At("RETURN"))
      private boolean neobridge$active(boolean down) {
         return down && this.isConflictContextAndModifierActive();
      }

      /** Repor a tecla de origem repoe o modificador dela; outra tecla, posta por um ecra que nao os conhece, fica sem nenhum. */
      @Inject(method = "setKey", at = @At("HEAD"))
      private void neobridge$plainKey(InputConstants.Key chosen, CallbackInfo ci) {
         this.neobridge$modifier = chosen.equals(this.defaultKey) ? this.neobridge$defaultModifier : KeyModifier.NONE;
      }

      @ModifyReturnValue(method = "isDefault", at = @At("RETURN"))
      private boolean neobridge$sameModifier(boolean same) {
         return same && this.neobridge$modifier == this.neobridge$defaultModifier;
      }

      @WrapMethod(method = "getTranslatedKeyMessage")
      private Component neobridge$combinedName(Operation<Component> original) {
         return this.neobridge$modifier.getCombinedName(this.key, original::call);
      }

      @Inject(method = "same", at = @At("HEAD"), cancellable = true)
      private void neobridge$same(KeyMapping other, CallbackInfoReturnable<Boolean> cir) {
         if (!NeoModManager.hasMods()) {
            return;
         }

         IKeyMappingExtension ext = (IKeyMappingExtension)other;
         IKeyConflictContext mine = this.neobridge$comparedContext();
         IKeyConflictContext theirs = ((KeyMappingCompat.Extended)other).neobridge$comparedContext();
         boolean same = false;
         if (mine.conflicts(theirs) || theirs.conflicts(mine)) {
            KeyModifier modifier = ext.getKeyModifier();
            if (this.neobridge$modifier.matches(ext.getKey()) || modifier.matches(this.key)) {
               same = true;
            } else if (this.key.equals(ext.getKey())) {
               // no jogo, Shift+E atropela o E; nos ecras nao
               same = this.neobridge$modifier == modifier
                  || mine.conflicts(KeyConflictContext.IN_GAME) && (this.neobridge$modifier == KeyModifier.NONE || modifier == KeyModifier.NONE);
            }
         }

         cir.setReturnValue(same);
      }

      @Override
      public void neobridge$click() {
         this.clickCount++;
      }

      @Override
      public void neobridge$init(IKeyConflictContext context, KeyModifier modifier) {
         neobridge$lookup.remove((KeyMapping)(Object)this);
         this.neobridge$context = context;
         this.neobridge$defaultModifier = modifier;
         this.neobridge$modifier = modifier.matches(this.key) ? KeyModifier.NONE : modifier;
         neobridge$lookup.put(this.key, (KeyMapping)(Object)this);
      }

      @Override
      public void neobridge$compareIn(IKeyConflictContext context) {
         this.neobridge$comparedContext = context;
      }

      @Override
      public IKeyConflictContext neobridge$comparedContext() {
         return this.neobridge$comparedContext != null ? this.neobridge$comparedContext : this.neobridge$context;
      }

      @Override
      public InputConstants.Key getKey() {
         return this.key;
      }

      @Override
      public void setKeyConflictContext(IKeyConflictContext context) {
         this.neobridge$context = context;
      }

      @Override
      public IKeyConflictContext getKeyConflictContext() {
         return this.neobridge$context;
      }

      @Override
      public KeyModifier getDefaultKeyModifier() {
         return this.neobridge$defaultModifier;
      }

      @Override
      public KeyModifier getKeyModifier() {
         return this.neobridge$modifier;
      }

      @Override
      public void setKeyModifierAndCode(KeyModifier modifier, InputConstants.Key chosen) {
         neobridge$lookup.remove((KeyMapping)(Object)this);
         this.key = chosen;
         this.neobridge$modifier = modifier.matches(chosen) ? KeyModifier.NONE : modifier;
         neobridge$lookup.put(chosen, (KeyMapping)(Object)this);
      }
   }

   /** O modificador vai para o options.txt como no NeoForge: "key.keyboard.x:CONTROL". */
   @Mixin(Options.class)
   public abstract static class Saved {
      @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
      private void neobridge$contexts(CallbackInfo ci) {
         Options o = (Options)(Object)this;
         for (KeyMapping mapping : List.of(o.keyUp, o.keyLeft, o.keyDown, o.keyRight, o.keyJump, o.keyShift, o.keySprint, o.keyAttack, o.keyChat, o.keyPlayerList, o.keyCommand, o.keyTogglePerspective, o.keySmoothCamera)) {
            ((KeyMappingCompat.Extended)mapping).neobridge$compareIn(KeyConflictContext.IN_GAME);
         }
      }

      @ModifyExpressionValue(method = "processOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;saveString()Ljava/lang/String;"))
      private String neobridge$write(String saved, @Local KeyMapping mapping) {
         KeyModifier modifier = ((IKeyMappingExtension)mapping).getKeyModifier();
         return modifier == KeyModifier.NONE ? saved : saved + ":" + modifier;
      }

      @WrapOperation(
         method = "processOptions",
         at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(Ljava/lang/String;)Lcom/mojang/blaze3d/platform/InputConstants$Key;")
      )
      private InputConstants.Key neobridge$read(String saved, Operation<InputConstants.Key> original, @Share("modificador") LocalRef<KeyModifier> modifier) {
         int colon = saved.indexOf(':');
         modifier.set(colon < 0 ? KeyModifier.NONE : KeyModifier.valueFromString(saved.substring(colon + 1)));
         return original.call(colon < 0 ? saved : saved.substring(0, colon));
      }

      @WrapOperation(
         method = "processOptions",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;setKey(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V")
      )
      private void neobridge$restore(KeyMapping mapping, InputConstants.Key key, Operation<Void> original, @Share("modificador") LocalRef<KeyModifier> modifier) {
         original.call(mapping, key);
         ((IKeyMappingExtension)mapping).setKeyModifierAndCode(modifier.get(), key);
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class Start {
      @WrapOperation(method = "<init>", at = @At(value = "NEW", target = "(Lnet/minecraft/client/Minecraft;Ljava/io/File;)Lnet/minecraft/client/Options;"))
      private Options neobridge$earlyOptions(Minecraft self, File directory, Operation<Options> original) {
         Options early = EarlyOptions.take();
         return early != null ? early : original.call(self, directory);
      }
   }

   /** Escolher uma tecla com Ctrl, Shift ou Alt: so se guarda quando se larga tudo, para "Ctrl" sozinho tambem servir. */
   @Mixin(KeyBindsScreen.class)
   public abstract static class Screen extends OptionsSubScreen {
      @Shadow
      public KeyMapping selectedKey;
      @Shadow
      public long lastKeySelection;
      @Shadow
      private KeyBindsList keyBindsList;
      @Unique
      private InputConstants.Key neobridge$pressed = InputConstants.UNKNOWN;
      @Unique
      private InputConstants.Key neobridge$pressedModifier = InputConstants.UNKNOWN;
      @Unique
      private boolean neobridge$keyHeld;
      @Unique
      private boolean neobridge$modifierHeld;

      private Screen() {
         super(null, null, null);
      }

      @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
      private void neobridge$press(int code, int scan, int modifiers, CallbackInfoReturnable<Boolean> cir) {
         if (this.selectedKey == null || !NeoModManager.hasMods()) {
            return;
         }

         InputConstants.Key key = InputConstants.getKey(code, scan);
         if (this.neobridge$pressedModifier == InputConstants.UNKNOWN && KeyModifier.isKeyCodeModifier(key)) {
            this.neobridge$pressedModifier = key;
            this.neobridge$modifierHeld = true;
         } else {
            this.neobridge$pressed = key;
            this.neobridge$keyHeld = true;
         }

         cir.setReturnValue(true);
      }

      @Override
      public boolean keyReleased(int code, int scan, int modifiers) {
         // 63 e o Fn do Mac, que so chega ao largar
         if (this.selectedKey == null || !NeoModManager.hasMods() || Minecraft.ON_OSX && scan == 63) {
            return super.keyReleased(code, scan, modifiers);
         }

         IKeyMappingExtension mapping = (IKeyMappingExtension)this.selectedKey;
         if (code == InputConstants.KEY_ESCAPE) {
            mapping.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN);
            this.neobridge$keyHeld = false;
            this.neobridge$modifierHeld = false;
         } else {
            InputConstants.Key key = InputConstants.getKey(code, scan);
            if (this.neobridge$pressed.equals(key)) {
               this.neobridge$keyHeld = false;
            } else if (this.neobridge$pressedModifier.equals(key)) {
               this.neobridge$modifierHeld = false;
            }

            if (this.neobridge$keyHeld || this.neobridge$modifierHeld) {
               return true;
            }

            boolean alone = this.neobridge$pressed.equals(InputConstants.UNKNOWN);
            mapping.setKeyModifierAndCode(
               alone ? KeyModifier.NONE : KeyModifier.getKeyModifier(this.neobridge$pressedModifier), alone ? this.neobridge$pressedModifier : this.neobridge$pressed
            );
         }

         this.neobridge$pressed = InputConstants.UNKNOWN;
         this.neobridge$pressedModifier = InputConstants.UNKNOWN;
         this.selectedKey = null;
         this.lastKeySelection = Util.getMillis();
         this.keyBindsList.resetMappingAndUpdateButtons();
         return true;
      }
   }
}
