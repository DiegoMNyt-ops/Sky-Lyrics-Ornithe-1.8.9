package com.kjell.spotifylyrics;

import com.kjell.spotifylyrics.core.Canvas;
import com.kjell.spotifylyrics.core.Colors;
import com.kjell.spotifylyrics.core.Txt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

public final class LegacyCanvas implements Canvas {
   private final Minecraft mc = Minecraft.getInstance();
   private final TextRenderer font = this.mc.textRenderer;
   private final Window res = new Window(this.mc);

   static String styled(Txt t) {
      if (t.role == Txt.Role.SKY) {
         return "§o" + t.text;
      } else {
         return t.role == Txt.Role.CROSSHAIR ? "§l" + t.text : t.text;
      }
   }

   @Override
   public int width() {
      return this.res.getScaledWidth();
   }

   @Override
   public int height() {
      return this.res.getScaledHeight();
   }

   @Override
   public int lineHeight() {
      return this.font.fontHeight;
   }

   @Override
   public int textWidth(Txt text) {
      return this.font.getWidth(styled(text));
   }

   @Override
   public void text(Txt text, int x, int y, int argb) {
      if (argb >>> 24 >= 4) {
         GlStateManager.enableBlend();
         GlStateManager.blendFuncSeparate(770, 771, 1, 0);
         this.font.draw(styled(text), x, y, argb, false);
      }
   }

   @Override
   public void fill(int x0, int y0, int x1, int y1, int argb) {
      GuiElement.fill(x0, y0, x1, y1, argb);
   }

   @Override
   public void fillGradient(int x0, int y0, int x1, int y1, int argbTop, int argbBottom) {
      int rows = Math.max(1, y1 - y0);

      for (int i = 0; i < rows; i++) {
         float t = (float)i / rows;
         int a = Math.round((argbTop >>> 24) * (1.0F - t) + (argbBottom >>> 24) * t);
         this.fill(x0, y0 + i, x1, y0 + i + 1, a << 24 | Colors.mix(argbTop, argbBottom, t));
      }
   }

   @Override
   public void push() {
      GlStateManager.pushMatrix();
   }

   @Override
   public void pop() {
      GlStateManager.popMatrix();
   }

   @Override
   public void translate(float x, float y) {
      GlStateManager.translatef(x, y, 0.0F);
   }

   @Override
   public void scale(float s) {
      GlStateManager.scalef(s, s, 1.0F);
   }

   @Override
   public void enableScissor(int x0, int y0, int x1, int y1) {
      int f = this.res.getScale();
      GL11.glEnable(3089);
      GL11.glScissor(x0 * f, this.mc.height - y1 * f, Math.max(0, (x1 - x0) * f), Math.max(0, (y1 - y0) * f));
   }

   @Override
   public void disableScissor() {
      GL11.glDisable(3089);
   }
}
