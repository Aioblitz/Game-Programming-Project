import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class RedCoinPickup {

   private static final int FRAME_SIZE = 16;
   private static final int DRAW_SCALE = 2;
   private static final int DRAW_SIZE = FRAME_SIZE * DRAW_SCALE;
   private static final int FRAME_COUNT = 12;
   private static final int ANIMATION_DELAY = 5;

   private BufferedImage spriteSheet;
   private int x;
   private int y;
   private int animationFrame;
   private int animationTimer;
   private boolean collected;

   public RedCoinPickup(int x, int y) {
      this.x = x;
      this.y = y;
      spriteSheet = ImageManager.loadBufferedImage("Assets/images/coin.png");
   }

   public void update() {
      if (collected) return;

      animationTimer++;

      if (animationTimer >= ANIMATION_DELAY) {
         animationTimer = 0;
         animationFrame = (animationFrame + 1) % FRAME_COUNT;
      }
   }

   public void draw(Graphics2D g2, int cameraX, int cameraY) {
      if (collected) return;

      int sourceX = animationFrame * FRAME_SIZE;
      int screenX = x - cameraX;
      int screenY = y - cameraY;
      Composite oldComposite = g2.getComposite();

      g2.drawImage(
         spriteSheet,
         screenX,
         screenY,
         screenX + DRAW_SIZE,
         screenY + DRAW_SIZE,
         sourceX,
         0,
         sourceX + FRAME_SIZE,
         FRAME_SIZE,
         null
      );

      g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, 0.55f));
      g2.setColor(new Color(225, 30, 35));
      g2.fillOval(screenX, screenY, DRAW_SIZE, DRAW_SIZE);
      g2.setComposite(oldComposite);
   }

   public boolean collectIfTouched(Player player) {
      if (collected || !getBounds().intersects(player.getBounds())) {
         return false;
      }

      collected = true;
      return true;
   }

   public Rectangle getBounds() {
      return new Rectangle(x, y, DRAW_SIZE, DRAW_SIZE);
   }
}
