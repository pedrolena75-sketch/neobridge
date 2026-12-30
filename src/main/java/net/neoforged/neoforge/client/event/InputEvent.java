package net.neoforged.neoforge.client.event;

import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class InputEvent extends Event {
   protected InputEvent() {
   }

   public static class Key extends InputEvent {
      private final int key;
      private final int scanCode;
      private final int action;
      private final int modifiers;

      public Key(int key, int scanCode, int action, int modifiers) {
         this.key = key;
         this.scanCode = scanCode;
         this.action = action;
         this.modifiers = modifiers;
      }

      public int getKey() {
         return this.key;
      }

      public int getScanCode() {
         return this.scanCode;
      }

      public int getAction() {
         return this.action;
      }

      public int getModifiers() {
         return this.modifiers;
      }
   }

   public abstract static class MouseButton extends InputEvent {
      private final int button;
      private final int action;
      private final int modifiers;

      protected MouseButton(int button, int action, int modifiers) {
         this.button = button;
         this.action = action;
         this.modifiers = modifiers;
      }

      public int getButton() {
         return this.button;
      }

      public int getAction() {
         return this.action;
      }

      public int getModifiers() {
         return this.modifiers;
      }

      public static class Post extends InputEvent.MouseButton {
         public Post(int button, int action, int modifiers) {
            super(button, action, modifiers);
         }
      }

      public static class Pre extends InputEvent.MouseButton implements ICancellableEvent {
         public Pre(int button, int action, int modifiers) {
            super(button, action, modifiers);
         }
      }
   }

   public static class InteractionKeyMappingTriggered extends InputEvent implements ICancellableEvent {
      private final int button;
      private final net.minecraft.client.KeyMapping keyMapping;
      private final net.minecraft.world.InteractionHand hand;
      private boolean handSwing = true;

      public InteractionKeyMappingTriggered(int button, net.minecraft.client.KeyMapping keyMapping, net.minecraft.world.InteractionHand hand) {
         this.button = button;
         this.keyMapping = keyMapping;
         this.hand = hand;
      }

      public boolean isAttack() {
         return this.button == 0;
      }

      public boolean isUseItem() {
         return this.button == 1;
      }

      public boolean isPickBlock() {
         return this.button == 2;
      }

      public void setSwingHand(boolean value) {
         this.handSwing = value;
      }

      public boolean shouldSwingHand() {
         return this.handSwing;
      }

      public net.minecraft.world.InteractionHand getHand() {
         return this.hand;
      }

      public net.minecraft.client.KeyMapping getKeyMapping() {
         return this.keyMapping;
      }
   }

   public static class MouseScrollingEvent extends InputEvent implements ICancellableEvent {
      private final double scrollDeltaX;
      private final double scrollDeltaY;
      private final boolean leftDown;
      private final boolean rightDown;
      private final boolean middleDown;
      private final double mouseX;
      private final double mouseY;

      public MouseScrollingEvent(
         double scrollDeltaX, double scrollDeltaY, boolean leftDown, boolean rightDown, boolean middleDown, double mouseX, double mouseY
      ) {
         this.scrollDeltaX = scrollDeltaX;
         this.scrollDeltaY = scrollDeltaY;
         this.leftDown = leftDown;
         this.rightDown = rightDown;
         this.middleDown = middleDown;
         this.mouseX = mouseX;
         this.mouseY = mouseY;
      }

      /** Do Forge. */
      public double getDeltaX() {
         return this.getScrollDeltaX();
      }

      /** Do Forge. */
      public double getDeltaY() {
         return this.getScrollDeltaY();
      }

      public double getScrollDeltaX() {
         return this.scrollDeltaX;
      }

      public double getScrollDeltaY() {
         return this.scrollDeltaY;
      }

      public boolean isLeftDown() {
         return this.leftDown;
      }

      public boolean isRightDown() {
         return this.rightDown;
      }

      public boolean isMiddleDown() {
         return this.middleDown;
      }

      public double getMouseX() {
         return this.mouseX;
      }

      public double getMouseY() {
         return this.mouseY;
      }
   }
}
