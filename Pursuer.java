import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

public class Pursuer {

   private static final int FRAME_COUNT = 8;
   private static final int ATTACK_FRAME_COUNT = 8;
   private static final int DEATH_FRAME_COUNT = 4;
   private static final int ANIMATION_DELAY = 5;
   private static final int ATTACK_ANIMATION_DELAY = 5;
   private static final int DEATH_ANIMATION_DELAY = 8;
   private static final int SOURCE_LEFT = 56;
   private static final int SOURCE_TOP = 60;
   private static final int SOURCE_WIDTH = 42;
   private static final int SOURCE_HEIGHT = 33;
   private static final int ATTACK_FRAME_WIDTH = 150;
   private static final int ATTACK_SOURCE_LEFT = 32;
   private static final int ATTACK_SOURCE_TOP = 52;
   private static final int ATTACK_SOURCE_WIDTH = 92;
   private static final int ATTACK_SOURCE_HEIGHT = 50;
   private static final int ATTACK_ACTIVE_FRAME = 4;
   private static final int DEATH_FRAME_WIDTH = 150;
   private static final int DEATH_SOURCE_LEFT = 50;
   private static final int DEATH_SOURCE_TOP = 58;
   private static final int DEATH_SOURCE_WIDTH = 58;
   private static final int DEATH_SOURCE_HEIGHT = 46;
   private static final int DRAW_WIDTH = 96;
   private static final int DRAW_HEIGHT = 76;
   private static final int ATTACK_DRAW_WIDTH = 182;
   private static final int ATTACK_DRAW_HEIGHT = 109;
   private static final int DEATH_DRAW_WIDTH = 96;
   private static final int DEATH_DRAW_HEIGHT = 76;
   private static final int DEATH_COLLISION_HEIGHT = 68;
   private static final int SPAWN_DELAY_FRAMES = 300;
   private static final double ATTACK_DISTANCE = 56.0;
   private static final double ATTACK_HIT_DISTANCE = 72.0;
   private static final double CLOSE_DISTANCE = 95.0;
   private static final double FADE_DISTANCE = 400.0;
   private static final double BASE_MOVE_SPEED = 3.0;
   private static final double SPEED_BOOST = 1.5;
   private static final double DEATH_GRAVITY = 0.8;
   private static final double DEATH_MAX_FALL_SPEED = 14.0;

   private Player player;
   private BufferedImage spriteSheet;
   private BufferedImage attackSpriteSheet;
   private BufferedImage deathSpriteSheet;
   private int frameWidth;
   private int frameHeight;
   private int animationFrame;
   private int animationTimer;
   private int followDelayTimer;
   private boolean facingRight;
   private boolean attacking;
   private boolean attackHitPlayer;
   private boolean attackHitUsed;
   private boolean defeated;
   private boolean deathAnimationFinished;
   private boolean deathOnGround;
   private double x;
   private double y;
   private double moveSpeed;
   private double deathVelocityY;

   public Pursuer(Player player, int cameraX, int cameraY, int viewWidth) {
      this.player = player;
      spriteSheet = ImageManager.loadBufferedImage("Assets/images/Flight.png");
      attackSpriteSheet = ImageManager.loadBufferedImage("Assets/images/Attack.png");
      deathSpriteSheet = ImageManager.loadBufferedImage("Assets/images/Death.png");
      frameWidth = spriteSheet.getWidth() / FRAME_COUNT;
      frameHeight = spriteSheet.getHeight();

      x = cameraX + viewWidth / 2.0 - DRAW_WIDTH / 2.0;
      y = cameraY - DRAW_HEIGHT - 20;
      followDelayTimer = SPAWN_DELAY_FRAMES;
      facingRight = false;
      moveSpeed = BASE_MOVE_SPEED;
   }

   public void update() {
      update(null);
   }

   public void update(List<Rectangle> solids) {
      if (defeated) {
         updateDeathAnimation();
         updateDeathFall(solids);
         return;
      }

      double playerCenterX = player.getX() + player.getWidth() / 2.0;
      double playerCenterY = player.getY() + player.getHeight() / 2.0;
      double followerCenterX = x + DRAW_WIDTH / 2.0;
      double followerCenterY = y + DRAW_HEIGHT / 2.0;
      facingRight = playerCenterX > followerCenterX;

      if (followDelayTimer > 0) {
         followDelayTimer--;
         return;
      }

      double dx = playerCenterX - followerCenterX;
      double dy = playerCenterY - followerCenterY;
      double distance = Math.sqrt(dx * dx + dy * dy);

      if (attacking) {
         updateAttackAnimation(distance);
         return;
      }

      if (distance <= ATTACK_DISTANCE) {
         startAttack();
         updateAttackAnimation(distance);
         return;
      }

      updateAnimation();

      if (distance == 0) return;

      move(dx / distance, dy / distance);
   }

   private void startAttack() {
      attacking = true;
      attackHitUsed = false;
      animationFrame = 0;
      animationTimer = 0;
   }

   private void updateAttackAnimation(double distance) {
      animationTimer++;

      if (!attackHitUsed && animationFrame >= ATTACK_ACTIVE_FRAME && distance <= ATTACK_HIT_DISTANCE) {
         attackHitPlayer = true;
         attackHitUsed = true;
      }

      if (animationTimer >= ATTACK_ANIMATION_DELAY) {
         animationTimer = 0;

         if (animationFrame < ATTACK_FRAME_COUNT - 1) {
            animationFrame++;
         }
         else {
            attacking = false;
            animationFrame = 0;
         }
      }
   }

   private void updateAnimation() {
      animationTimer++;

      if (animationTimer >= ANIMATION_DELAY) {
         animationTimer = 0;
         animationFrame = (animationFrame + 1) % FRAME_COUNT;
      }
   }

   private void updateDeathAnimation() {
      if (deathAnimationFinished) return;

      animationTimer++;

      if (animationTimer >= DEATH_ANIMATION_DELAY) {
         animationTimer = 0;

         if (animationFrame < DEATH_FRAME_COUNT - 1) {
            animationFrame++;
         }
         else {
            deathAnimationFinished = true;
         }
      }
   }

   private void updateDeathFall(List<Rectangle> solids) {
      if (deathOnGround) return;

      deathVelocityY = Math.min(deathVelocityY + DEATH_GRAVITY, DEATH_MAX_FALL_SPEED);
      y = y + deathVelocityY;

      if (solids == null) return;

      Rectangle deathBounds = getDeathBounds();

      for (Rectangle solid : solids) {
         if (deathBounds.intersects(solid)) {
            y = solid.y - DEATH_COLLISION_HEIGHT;
            deathVelocityY = 0;
            deathOnGround = true;
            return;
         }
      }
   }

   private void move(double directionX, double directionY) {
      x = x + directionX * moveSpeed;
      y = y + directionY * moveSpeed;
   }

   public void speedUp() {
      if (defeated) return;

      moveSpeed = moveSpeed + SPEED_BOOST;
   }

   public void defeatAtPlayer() {
      defeated = true;
      attacking = false;
      attackHitPlayer = false;
      deathAnimationFinished = false;
      deathOnGround = false;
      animationFrame = 0;
      animationTimer = 0;
      followDelayTimer = 0;
      deathVelocityY = 0;
      x = player.getX() + player.getWidth() / 2.0 - DEATH_DRAW_WIDTH / 2.0;
      y = player.getY() + player.getHeight() / 2.0 - DEATH_DRAW_HEIGHT / 2.0;
      facingRight = false;
   }

   public void draw(Graphics2D g2, int cameraX, int cameraY) {
      if (defeated) {
         drawDeath(g2, cameraX, cameraY);
         return;
      }

      if (attacking) {
         drawAttack(g2, cameraX, cameraY);
         return;
      }

      int sourceX = animationFrame * frameWidth + SOURCE_LEFT;
      int sourceY = SOURCE_TOP;
      int screenX = (int) Math.round(x) - cameraX;
      int screenY = (int) Math.round(y) - cameraY;
      int destinationX1 = screenX;
      int destinationX2 = screenX + DRAW_WIDTH;
      Composite oldComposite = g2.getComposite();

      if (!facingRight) {
         destinationX1 = screenX + DRAW_WIDTH;
         destinationX2 = screenX;
      }

      g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, getAlpha()));
      g2.drawImage(
         spriteSheet,
         destinationX1,
         screenY,
         destinationX2,
         screenY + DRAW_HEIGHT,
         sourceX,
         sourceY,
         sourceX + SOURCE_WIDTH,
         sourceY + SOURCE_HEIGHT,
         null
      );
      g2.setComposite(oldComposite);
   }

   private void drawAttack(Graphics2D g2, int cameraX, int cameraY) {
      int sourceX = animationFrame * ATTACK_FRAME_WIDTH + ATTACK_SOURCE_LEFT;
      int sourceY = ATTACK_SOURCE_TOP;
      int screenX = (int) Math.round(x) - cameraX - (ATTACK_DRAW_WIDTH - DRAW_WIDTH) / 2;
      int screenY = (int) Math.round(y) - cameraY;
      int destinationX1 = screenX;
      int destinationX2 = screenX + ATTACK_DRAW_WIDTH;
      Composite oldComposite = g2.getComposite();

      if (!facingRight) {
         destinationX1 = screenX + ATTACK_DRAW_WIDTH;
         destinationX2 = screenX;
      }

      g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, getAlpha()));
      g2.drawImage(
         attackSpriteSheet,
         destinationX1,
         screenY,
         destinationX2,
         screenY + ATTACK_DRAW_HEIGHT,
         sourceX,
         sourceY,
         sourceX + ATTACK_SOURCE_WIDTH,
         sourceY + ATTACK_SOURCE_HEIGHT,
         null
      );
      g2.setComposite(oldComposite);
   }

   public boolean consumePlayerHit() {
      boolean wasHit = attackHitPlayer;
      attackHitPlayer = false;
      return wasHit;
   }

   private void drawDeath(Graphics2D g2, int cameraX, int cameraY) {
      int sourceX = animationFrame * DEATH_FRAME_WIDTH + DEATH_SOURCE_LEFT;
      int sourceY = DEATH_SOURCE_TOP;
      int screenX = (int) Math.round(x) - cameraX;
      int screenY = (int) Math.round(y) - cameraY;

      g2.drawImage(
         deathSpriteSheet,
         screenX,
         screenY,
         screenX + DEATH_DRAW_WIDTH,
         screenY + DEATH_DRAW_HEIGHT,
         sourceX,
         sourceY,
         sourceX + DEATH_SOURCE_WIDTH,
         sourceY + DEATH_SOURCE_HEIGHT,
         null
      );
   }

   private float getAlpha() {
      if (defeated) return 1.0f;

      double playerCenterX = player.getX() + player.getWidth() / 2.0;
      double playerCenterY = player.getY() + player.getHeight() / 2.0;
      double followerCenterX = x + DRAW_WIDTH / 2.0;
      double followerCenterY = y + DRAW_HEIGHT / 2.0;
      double dx = playerCenterX - followerCenterX;
      double dy = playerCenterY - followerCenterY;
      double distance = Math.sqrt(dx * dx + dy * dy);

      if (distance <= CLOSE_DISTANCE) {
         return 1.0f;
      }

      double fadeRange = FADE_DISTANCE - CLOSE_DISTANCE;
      double fadeAmount = (distance - CLOSE_DISTANCE) / fadeRange;
      double alpha = 1.0 - fadeAmount;

      return (float) Math.max(0.0, Math.min(1.0, alpha));
   }

   private Rectangle getDeathBounds() {
      return new Rectangle(
         (int) Math.round(x),
         (int) Math.round(y),
         DEATH_DRAW_WIDTH,
         DEATH_COLLISION_HEIGHT
      );
   }
}
