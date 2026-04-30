import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;

public class SpikeSet {

   private static final int SPIKE_HEIGHT = 16;

   private Rectangle bounds;
   private boolean pointsRight;

   public SpikeSet(Rectangle bounds, boolean pointsRight) {
      this.bounds = bounds;
      this.pointsRight = pointsRight;
   }

   public void draw(Graphics2D g2, int cameraX, int cameraY) {
      int screenX = bounds.x - cameraX;
      int screenY = bounds.y - cameraY;

      g2.setColor(new Color(82, 91, 102));

      for (int y = 0; y < bounds.height; y += SPIKE_HEIGHT) {
         Polygon spike = createSpike(screenX, screenY + y, Math.min(SPIKE_HEIGHT, bounds.height - y));
         g2.fillPolygon(spike);
         g2.setColor(new Color(35, 40, 48));
         g2.drawPolygon(spike);
         g2.setColor(new Color(82, 91, 102));
      }
   }

   private Polygon createSpike(int screenX, int screenY, int spikeHeight) {
      Polygon spike = new Polygon();

      if (pointsRight) {
         spike.addPoint(screenX, screenY);
         spike.addPoint(screenX + bounds.width, screenY + spikeHeight / 2);
         spike.addPoint(screenX, screenY + spikeHeight);
      }
      else {
         spike.addPoint(screenX + bounds.width, screenY);
         spike.addPoint(screenX, screenY + spikeHeight / 2);
         spike.addPoint(screenX + bounds.width, screenY + spikeHeight);
      }

      return spike;
   }

   public boolean touches(Player player) {
      return bounds.intersects(player.getBounds());
   }

   public int getKnockbackDirection() {
      return pointsRight ? 1 : -1;
   }
}
