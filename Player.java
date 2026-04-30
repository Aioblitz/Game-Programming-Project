import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JPanel;

public class Player {

   private static final int MOVE_SPEED = 6;
   private static final int JUMP_SPEED = -18;
   private static final int WALL_JUMP_PUSH_SPEED = 9;
   private static final int WALL_JUMP_PUSH_TIME = 12;
   private static final int GRAVITY = 1;
   private static final int MAX_FALL_SPEED = 18;
   private static final int FRAME_COLUMNS = 8;
   private static final int FRAME_ROWS = 8;
   private static final int IDLE_ROW = 0;
   private static final int IDLE_FRAMES = 4;
   private static final int RUN_FRAMES = 8;
   private static final int RUN_RIGHT_ROW = 2;
   private static final int HIT_ROW = 6;
   private static final int HIT_FRAMES = 4;
   private static final int DEATH_ROW = 7;
   private static final int DEATH_FRAMES = 4;
   private static final int DEATH_HOLD_TIME = 30;
   private static final int ANIMATION_DELAY = 6;
   private static final int IDLE_START_DELAY = 8;
   private static final int DRAW_SCALE = 2;
   private static final int BODY_LEFT = 8;
   private static final int BODY_RIGHT = 22;
   private static final int BODY_TOP = 10;
   private static final int BODY_BOTTOM = 28;
   private static final int SPIKE_BUMP_SPEED_X = 8;
   private static final int SPIKE_BUMP_SPEED_Y = -10;
   private static final int SPIKE_BUMP_TIME = 10;
   private static final int HIT_ANIMATION_TIME = HIT_FRAMES * ANIMATION_DELAY;

   private JPanel panel;
   private int worldWidth;
   private int worldHeight;

   private int x;
   private int y;
   private int velocityY;
   private boolean onGround;
   private boolean touchingWallLeft;
   private boolean touchingWallRight;
   private boolean jumpWasDown;
   private boolean facingRight;
   private boolean running;
   private boolean wallJumpLockedUntilGrounded;
   private int wallJumpDirection;
   private int wallJumpPushTimer;
   private int spikeBumpDirection;
   private int spikeBumpTimer;
   private int hitAnimationTimer;
   private boolean dying;
   private boolean deathFinished;
   private int deathHoldTimer;
   private int animationFrame;
   private int animationTimer;
   private int idleStartTimer;

   private BufferedImage spriteSheet;
   private int frameWidth;
   private int frameHeight;

   public Player(JPanel panel, int worldWidth, int worldHeight) {
      this.panel = panel;
      this.worldWidth = worldWidth;
      this.worldHeight = worldHeight;
      facingRight = true;

      spriteSheet = ImageManager.loadBufferedImage("Assets/images/knight.png");
      frameWidth = spriteSheet.getWidth() / FRAME_COLUMNS;
      frameHeight = spriteSheet.getHeight() / FRAME_ROWS;
   }

   public void update(boolean movingLeft, boolean movingRight, boolean jumping, List<Rectangle> solids) {
      if (!panel.isVisible()) return;
      if (dying) {
         updateDeathAnimation();
         return;
      }

      int dx = 0;

      if (movingLeft && !movingRight) {
         dx = dx - MOVE_SPEED;
         facingRight = false;
      }

      if (movingRight && !movingLeft) {
         dx = dx + MOVE_SPEED;
         facingRight = true;
      }

      boolean jumpPressed = jumping && !jumpWasDown;
      jumpWasDown = jumping;

      if (jumpPressed && onGround) {
         velocityY = JUMP_SPEED;
         onGround = false;
         SoundManager.getInstance().playClip("jump", false);
      }
      else if (jumpPressed && !wallJumpLockedUntilGrounded && (touchingWallLeft || touchingWallRight)) {
         velocityY = JUMP_SPEED;
         onGround = false;
         wallJumpDirection = touchingWallLeft ? 1 : -1;
         wallJumpPushTimer = WALL_JUMP_PUSH_TIME;
         facingRight = wallJumpDirection > 0;
         SoundManager.getInstance().playClip("jump", false);
      }

      if (wallJumpPushTimer > 0) {
         dx = dx + wallJumpDirection * WALL_JUMP_PUSH_SPEED;
         wallJumpPushTimer--;
      }

      if (spikeBumpTimer > 0) {
         dx = spikeBumpDirection * SPIKE_BUMP_SPEED_X;
         spikeBumpTimer--;
      }

      updateAnimation(dx != 0);
      moveHorizontal(dx, solids);

      velocityY = Math.min(velocityY + GRAVITY, MAX_FALL_SPEED);
      moveVertical(velocityY, solids);
      updateWallContact(solids);

      if (onGround) {
         wallJumpLockedUntilGrounded = false;
      }
   }

   private void updateAnimation(boolean isRunning) {
      if (hitAnimationTimer > 0) {
         hitAnimationTimer--;
         animationTimer++;

         if (animationTimer >= ANIMATION_DELAY) {
            animationTimer = 0;
            animationFrame = (animationFrame + 1) % HIT_FRAMES;
         }

         return;
      }

      if (running != isRunning) {
         if (running && !isRunning) {
            idleStartTimer = IDLE_START_DELAY;
         }

         animationFrame = 0;
         animationTimer = 0;
         running = isRunning;
      }

      if (!running && idleStartTimer > 0) {
         idleStartTimer--;
         return;
      }

      animationTimer++;

      if (animationTimer >= ANIMATION_DELAY) {
         animationTimer = 0;
         animationFrame = (animationFrame + 1) % getAnimationFrameCount();
      }
   }

   private void updateDeathAnimation() {
      animationTimer++;

      if (animationFrame < DEATH_FRAMES - 1) {
         if (animationTimer >= ANIMATION_DELAY) {
            animationTimer = 0;
            animationFrame++;
         }

         return;
      }

      if (deathHoldTimer > 0) {
         deathHoldTimer--;
      }
      else {
         deathFinished = true;
      }
   }

   private void moveHorizontal(int dx, List<Rectangle> solids) {
      x = clamp(x + dx, 0, worldWidth - getWidth());
      touchingWallLeft = false;
      touchingWallRight = false;

      Rectangle playerBounds = getBounds();

      for (Rectangle solid : solids) {
         if (playerBounds.intersects(solid)) {
            if (dx > 0) {
               x = solid.x - getWidth();
               touchingWallRight = true;
            }
            else if (dx < 0) {
               x = solid.x + solid.width;
               touchingWallLeft = true;
            }

            playerBounds = getBounds();
         }
      }
   }

   private void updateWallContact(List<Rectangle> solids) {
      touchingWallLeft = collidesAt(x - 1, y, solids);
      touchingWallRight = collidesAt(x + 1, y, solids);
   }

   private boolean collidesAt(int testX, int testY, List<Rectangle> solids) {
      Rectangle testBounds = new Rectangle(testX, testY, getWidth(), getHeight());

      for (Rectangle solid : solids) {
         if (testBounds.intersects(solid)) {
            return true;
         }
      }

      return false;
   }

   private void moveVertical(int dy, List<Rectangle> solids) {
      y = y + dy;
      onGround = false;

      Rectangle playerBounds = getBounds();

      for (Rectangle solid : solids) {
         if (playerBounds.intersects(solid)) {
            if (dy > 0) {
               y = solid.y - getHeight();
               velocityY = 0;
               onGround = true;
            }
            else if (dy < 0) {
               y = solid.y + solid.height;
               velocityY = 0;
            }

            playerBounds = getBounds();
         }
      }

      if (y < 0) {
         y = 0;
         velocityY = 0;
      }
   }

   public void respawn(int startX, int startY) {
      x = startX;
      y = startY;
      velocityY = 0;
      onGround = false;
      touchingWallLeft = false;
      touchingWallRight = false;
      jumpWasDown = false;
      wallJumpDirection = 0;
      wallJumpPushTimer = 0;
      wallJumpLockedUntilGrounded = false;
      spikeBumpDirection = 0;
      spikeBumpTimer = 0;
      hitAnimationTimer = 0;
      dying = false;
      deathFinished = false;
      deathHoldTimer = 0;
      animationFrame = 0;
      animationTimer = 0;
      idleStartTimer = 0;
      running = false;
   }

   public void draw(Graphics2D g2, int screenX, int screenY) {
      int row = getAnimationRow();
      int sourceX = animationFrame * frameWidth;
      int sourceY = row * frameHeight;
      int drawWidth = getDrawWidth();
      int drawHeight = getDrawHeight();
      int drawX = getDrawX(screenX);
      int drawY = screenY - BODY_TOP * DRAW_SCALE;
      int destinationX1 = drawX;
      int destinationX2 = drawX + drawWidth;

      if (shouldFlipFrame()) {
         destinationX1 = drawX + drawWidth;
         destinationX2 = drawX;
      }

      g2.drawImage(
         spriteSheet,
         destinationX1,
         drawY,
         destinationX2,
         drawY + drawHeight,
         sourceX,
         sourceY,
         sourceX + frameWidth,
         sourceY + frameHeight,
         null
      );
   }

   private int getDrawX(int screenX) {
      if (facingRight) {
         return screenX - BODY_LEFT * DRAW_SCALE;
      }

      return screenX - (frameWidth - BODY_RIGHT) * DRAW_SCALE;
   }

   private int getAnimationRow() {
      if (dying) return DEATH_ROW;

      if (hitAnimationTimer > 0) return HIT_ROW;

      if (!running) return IDLE_ROW;

      return RUN_RIGHT_ROW;
   }

   private boolean shouldFlipFrame() {
      return !facingRight;
   }

   private int getAnimationFrameCount() {
      if (dying) return DEATH_FRAMES;

      if (hitAnimationTimer > 0) return HIT_FRAMES;

      return running ? RUN_FRAMES : IDLE_FRAMES;
   }

   public int getX() {
      return x;
   }

   public void setX(int x) {
      this.x = x;
   }

   public int getY() {
      return y;
   }

   public void setY(int y) {
      this.y = y;
   }

   public Image getImage() {
      return spriteSheet;
   }

   public Rectangle getBounds() {
      return new Rectangle(x, y, getWidth(), getHeight());
   }

   public void hitSpikes(int knockbackDirection) {
      if (dying) return;

      velocityY = SPIKE_BUMP_SPEED_Y;
      spikeBumpDirection = knockbackDirection;
      spikeBumpTimer = SPIKE_BUMP_TIME;
      wallJumpDirection = 0;
      wallJumpPushTimer = 0;
      wallJumpLockedUntilGrounded = true;
      hitAnimationTimer = HIT_ANIMATION_TIME;
      animationFrame = 0;
      animationTimer = 0;
      facingRight = knockbackDirection > 0;
   }

   public void die() {
      if (dying) return;

      dying = true;
      deathFinished = false;
      deathHoldTimer = DEATH_HOLD_TIME;
      velocityY = 0;
      wallJumpDirection = 0;
      wallJumpPushTimer = 0;
      spikeBumpDirection = 0;
      spikeBumpTimer = 0;
      hitAnimationTimer = 0;
      animationFrame = 0;
      animationTimer = 0;
      running = false;
   }

   public boolean isDeathFinished() {
      return deathFinished;
   }

   public Rectangle2D.Double getBoundingRectangle() {
      return new Rectangle2D.Double(x, y, getWidth(), getHeight());
   }

   public int getWidth() {
      return (BODY_RIGHT - BODY_LEFT) * DRAW_SCALE;
   }

   public int getHeight() {
      return (BODY_BOTTOM - BODY_TOP) * DRAW_SCALE;
   }

   private int getDrawWidth() {
      return frameWidth * DRAW_SCALE;
   }

   private int getDrawHeight() {
      return frameHeight * DRAW_SCALE;
   }

   public int getCameraX() {
      return x - 200;
   }

   public int getCameraY() {
      return y - 200;
   }

   public int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(value, max));
   }
}
