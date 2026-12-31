package com.kjell.spotifylyrics;

import com.kjell.spotifylyrics.core.LyricsCore;
import com.kjell.spotifylyrics.core.SettingsMenu;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Mouse;

public class LyricsSettingsScreen extends Screen {
   private final LyricsCore core;
   private final Screen parent;
   public final SettingsMenu menu;

   public LyricsSettingsScreen(LyricsCore core, Screen parent) {
      this.core = core;
      this.parent = parent;
      this.menu = new SettingsMenu(core, () -> this.minecraft.openScreen(parent));
   }

   public boolean shouldPauseGame() {
      return false;
   }

   public void removed() {
      this.core.config().save();
   }

   public void render(int mx, int my, float partialTicks) {
      fill(0, 0, this.width, this.height, 1879048192);
      super.render(mx, my, partialTicks);
      this.menu.render(new LegacyCanvas(), mx, my);
      this.menu.pollButton(Mouse.isButtonDown(0), mx, my);
   }

   protected void mouseClicked(int x, int y, int button) {
      if (button != 0 || !this.menu.press(x, y)) {
         try {
         super.mouseClicked(x, y, button);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
      }
   }

   protected void mouseDragged(int x, int y, int button, long timeSinceLastClick) {
      this.menu.drag(x);
   }

   protected void mouseReleased(int x, int y, int button) {
      this.menu.release();
   }

   public void handleMouse() {
      try {
         super.handleMouse();
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) {
         int x = Mouse.getEventX() * this.width / this.minecraft.width;
         int y = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
         this.menu.scroll(x, y, Math.signum((float)wheel));
      }
   }
}
