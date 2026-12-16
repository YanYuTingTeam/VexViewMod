package lk.vexview.mc1122.flowview;

import lk.vexview.shared.FlowLane;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class VexFlowView {
   String f1;
   boolean f2;
   long f3 = 0L;
   public boolean f4;
   public int f5;
   int f6;
   int f7 = 0;
   FlowLane lane;

   public void m1(Pre var1) {
      FontRenderer var4 = Minecraft.getMinecraft().fontRenderer;
      int var5 = var1.getResolution().getScaledWidth();
      int var6 = var1.getResolution().getScaledHeight();
      if (this.m2()) {
         boolean moving = lane == null ? this.f6 <= var5 + var4.getStringWidth(this.f1)
               : lane.move(var5, var4::getStringWidth);
         if (moving) {
            if (this.f7 < 40) this.f7 += 4;
            if (lane == null) this.f6++;
         } else if (this.f7 > 0) {
            this.f7 -= 4;
         } else {
            this.f4 = true;
         }
      }

      int y = (int)(var6 * (this.f5 * 0.01));
      if (lane != null) {
         lane.draw(var5, var6, y, FlowTools.m1(this.f7), Gui::drawRect,
               (text, x, textY, color) -> var4.drawString(text, x, textY, color, false));
         return;
      }
      if (this.f2) Gui.drawRect(0, y, var5, y + 14, FlowTools.m1(this.f7));
      var4.drawString(this.f1, var5 - this.f6, y + 2, 16777215);
   }

   public VexFlowView(String var1, int var2, boolean var3) {
      this.f6 = 0;
      this.f4 = false;
      this.f1 = var1;
      this.f5 = var2;
      this.f2 = var3;
   }

   private boolean m2() {
      if (this.f3 == 0L) {
         this.f3 = System.currentTimeMillis();
         return true;
      } else if (System.currentTimeMillis() - this.f3 >= 17L) {
         this.f3 = System.currentTimeMillis();
         return true;
      } else {
         return false;
      }
   }
}
