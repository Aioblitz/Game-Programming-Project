import java.awt.Rectangle;

public class SpikePlacement {

   private Rectangle bounds;
   private boolean pointsRight;

   public SpikePlacement(Rectangle bounds, boolean pointsRight) {
      this.bounds = bounds;
      this.pointsRight = pointsRight;
   }

   public Rectangle getBounds() {
      return bounds;
   }

   public boolean pointsRight() {
      return pointsRight;
   }
}
