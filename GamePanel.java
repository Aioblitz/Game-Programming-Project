import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
   A component that displays all the game entities.
*/
public class GamePanel extends JPanel {

   private static final int VIEW_WIDTH = 800;
   private static final int VIEW_HEIGHT = 600;
   private static final int WORLD_WIDTH = 1600;
   private static final int WORLD_HEIGHT = 900;
   private static final int RESPAWN_Y = 940;
   private static final int TIMER_FRAMES_PER_SECOND = 60;

   private Player player;
   private Pursuer pursuer;
   private List<CoinPickup> speedCoins;
   private RedCoinPickup defeatCoin;
   private List<SpikeSet> spikes;
   private BackgroundManager backgroundManager;
   private TileMapManager tileMapManager;
   private TileMap tileMap;
   private List<Rectangle> solids;
   private LevelData currentLevelData;
   private Rectangle door;
   private Point playerStartPosition;
   private Timer gameTimer;
   private int currentLevel;
   private boolean gameWon;
   private boolean paused;
   private boolean touchingSpikes;
   private boolean pursuerSlain;
   private boolean playerDeathRespawnPending;
   private int elapsedTimerFrames;
   private int finalTimerFrames;

   private boolean movingLeft;
   private boolean movingRight;
   private boolean jumping;

   public GamePanel() {
      setPreferredSize(new Dimension(VIEW_WIDTH, VIEW_HEIGHT));
      setFocusable(true);
      setBackground(new Color(132, 199, 229));

      solids = new ArrayList<Rectangle>();
      speedCoins = new ArrayList<CoinPickup>();
      spikes = new ArrayList<SpikeSet>();

      gameTimer = new Timer(16, event -> {
         updateGameEntities();
         repaint();
      });
   }

   public void createGameEntities() {
      backgroundManager = new BackgroundManager(this, VIEW_WIDTH, VIEW_HEIGHT);
      tileMapManager = new TileMapManager();

      player = new Player(this, WORLD_WIDTH, WORLD_HEIGHT);
      elapsedTimerFrames = 0;
      finalTimerFrames = 0;
      loadLevel(1);
      paused = true;

      gameTimer.start();
   }

   private void loadLevel(int levelNumber) {
      currentLevel = levelNumber;
      gameWon = false;
      solids.clear();
      currentLevelData = tileMapManager.createLevel(currentLevel, WORLD_WIDTH, WORLD_HEIGHT);
      tileMap = currentLevelData.getTileMap();
      solids.addAll(tileMap.createSolidRectangles());

      solids.add(new Rectangle(-40, 0, 40, WORLD_HEIGHT));

      createStationaryEntities(currentLevelData);
      playerStartPosition = currentLevelData.getPlayerStartPosition();

      respawnPlayer(currentLevelData);
      createPursuer();
      movingLeft = false;
      movingRight = false;
      jumping = false;
      touchingSpikes = false;
      playerDeathRespawnPending = false;
   }

   private void createStationaryEntities(LevelData levelData) {
      Point defeatCoinPosition = levelData.getDefeatCoinPosition();

      door = levelData.getDoor();
      speedCoins.clear();
      spikes.clear();

      for (Point speedCoinPosition : levelData.getSpeedCoinPositions()) {
         speedCoins.add(new CoinPickup(speedCoinPosition.x, speedCoinPosition.y));
      }

      if (defeatCoinPosition != null) {
         defeatCoin = new RedCoinPickup(defeatCoinPosition.x, defeatCoinPosition.y);
      }
      else {
         defeatCoin = null;
      }

      for (SpikePlacement spikePlacement : levelData.getSpikePlacements()) {
         spikes.add(new SpikeSet(spikePlacement.getBounds(), spikePlacement.pointsRight()));
      }
   }

   @Override
   protected void paintComponent(Graphics g) {
      super.paintComponent(g);

      Graphics2D g2 = (Graphics2D) g.create();

      int cameraX = getCameraX();
      int cameraY = getCameraY();

      if (backgroundManager != null) {
         backgroundManager.draw(g2, -cameraX, -cameraY);
      }

      if (tileMap != null) {
         tileMap.draw(g2, cameraX, cameraY, VIEW_WIDTH, VIEW_HEIGHT);
      }

      drawDoor(g2, cameraX, cameraY);

      for (CoinPickup speedCoin : speedCoins) {
         speedCoin.draw(g2, cameraX, cameraY);
      }

      if (defeatCoin != null) {
         defeatCoin.draw(g2, cameraX, cameraY);
      }

      for (SpikeSet spikeSet : spikes) {
         spikeSet.draw(g2, cameraX, cameraY);
      }

      if (pursuer != null) {
         pursuer.draw(g2, cameraX, cameraY);
      }

      if (player != null) {
         player.draw(g2, player.getX() - cameraX, player.getY() - cameraY);
      }

      if (!gameWon) {
         drawTimer(g2);
      }

      if (gameWon) {
         drawWinMessage(g2);
      }

      if (paused) {
         drawPauseMessage(g2);
      }

      g2.dispose();
   }

   private void drawDoor(Graphics2D g2, int cameraX, int cameraY) {
      if (door == null) return;

      int x = door.x - cameraX;
      int y = door.y - cameraY;

      g2.setColor(new Color(91, 55, 34));
      g2.fillRect(x, y, door.width, door.height);
      g2.setColor(new Color(46, 27, 17));
      g2.drawRect(x, y, door.width, door.height);
      g2.setColor(new Color(238, 198, 94));
      g2.fillOval(x + door.width - 14, y + door.height / 2, 8, 8);
   }

   private void drawWinMessage(Graphics2D g2) {
      g2.setColor(new Color(0, 0, 0, 180));
      g2.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
      g2.setColor(Color.WHITE);
      g2.setFont(new Font("SansSerif", Font.BOLD, 38));
      g2.drawString("YOU WIN", 310, 290);

      g2.setFont(new Font("SansSerif", Font.BOLD, 22));

      if (pursuerSlain) {
         g2.drawString("Pursuer Slain", 324, 330);
      }
      else {
         g2.drawString("You Escaped", 336, 330);
      }

      g2.setFont(new Font("SansSerif", Font.BOLD, 18));
      g2.drawString("Time: " + formatTimer(finalTimerFrames), 358, 365);
   }

   private void drawPauseMessage(Graphics2D g2) {
      g2.setColor(new Color(0, 0, 0, 170));
      g2.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
      g2.setColor(Color.WHITE);
      g2.setFont(new Font("SansSerif", Font.BOLD, 38));
      g2.drawString("PAUSED", 320, 290);
      g2.setFont(new Font("SansSerif", Font.BOLD, 18));
      g2.drawString("Press Esc to unpause", 304, 325);
   }

   private void drawTimer(Graphics2D g2) {
      g2.setColor(new Color(0, 0, 0, 150));
      g2.fillRect(10, 10, 110, 28);
      g2.setColor(Color.WHITE);
      g2.setFont(new Font("SansSerif", Font.BOLD, 14));
      g2.drawString("Time: " + formatTimer(elapsedTimerFrames), 18, 29);
   }

   public void updateGameEntities() {
      if (paused) return;

      if (gameWon) return;

      updateElapsedTimer();

      if (player != null) {
         player.update(movingLeft, movingRight, jumping, solids);

         if (playerDeathRespawnPending) {
            if (pursuer != null) {
               pursuer.update(solids);
               pursuer.consumePlayerHit();
            }

            if (player.isDeathFinished()) {
               resetAfterForcedRespawn();
            }

            return;
         }

         if (player.getY() > RESPAWN_Y) {
            resetAfterForcedRespawn();
         }

         if (door != null && player.getBounds().intersects(door)) {
            if (currentLevel == 1) {
               loadLevel(2);
               return;
            }

            gameWon = true;
            finalTimerFrames = elapsedTimerFrames;
            movingLeft = false;
            movingRight = false;
            jumping = false;
         }

         for (CoinPickup speedCoin : speedCoins) {
            if (speedCoin.collectIfTouched(player) && pursuer != null) {
               SoundManager.getInstance().playClip("coin", false);
               pursuer.speedUp();
            }
         }

         if (defeatCoin != null && defeatCoin.collectIfTouched(player) && pursuer != null) {
            SoundManager.getInstance().playClip("coin", false);
            pursuer.defeatAtPlayer();
            pursuerSlain = true;
         }

         boolean currentlyTouchingSpikes = false;

         for (SpikeSet spikeSet : spikes) {
            if (spikeSet.touches(player)) {
               currentlyTouchingSpikes = true;
               break;
            }
         }

         if (currentlyTouchingSpikes && !touchingSpikes) {
            for (SpikeSet spikeSet : spikes) {
               if (spikeSet.touches(player)) {
                  player.hitSpikes(spikeSet.getKnockbackDirection());
                  break;
               }
            }
         }

         touchingSpikes = currentlyTouchingSpikes;
      }

      if (pursuer != null) {
         pursuer.update(solids);

         if (pursuer.consumePlayerHit()) {
            SoundManager.getInstance().playClip("bite", false);
            startPlayerDeathRespawn();
            return;
         }
      }

      for (CoinPickup speedCoin : speedCoins) {
         speedCoin.update();
      }

      if (defeatCoin != null) {
         defeatCoin.update();
      }
   }

   private void createPursuer() {
      pursuer = new Pursuer(player, getCameraX(), getCameraY(), VIEW_WIDTH);

      for (CoinPickup speedCoin : speedCoins) {
         if (speedCoin.isCollected()) {
            pursuer.speedUp();
         }
      }
   }

   private void resetAfterForcedRespawn() {
      createStationaryEntities(currentLevelData);
      respawnPlayer();
      createPursuer();
      pursuerSlain = false;
      movingLeft = false;
      movingRight = false;
      jumping = false;
      touchingSpikes = false;
      playerDeathRespawnPending = false;
   }

   private void startPlayerDeathRespawn() {
      player.die();
      playerDeathRespawnPending = true;
      movingLeft = false;
      movingRight = false;
      jumping = false;
   }

   private void respawnPlayer(LevelData levelData) {
      playerStartPosition = levelData.getPlayerStartPosition();
      respawnPlayer();
   }

   private void respawnPlayer() {
      if (playerStartPosition == null) {
         player.respawn(80, 780);
         return;
      }

      player.respawn(playerStartPosition.x, playerStartPosition.y);
   }

   public void setMovingLeft(boolean movingLeft) {
      this.movingLeft = movingLeft;
   }

   public void setMovingRight(boolean movingRight) {
      this.movingRight = movingRight;
   }

   public void setJumping(boolean jumping) {
      this.jumping = jumping;
   }

   public void togglePaused() {
      paused = !paused;
      movingLeft = false;
      movingRight = false;
      jumping = false;
      repaint();
   }

   public boolean isPaused() {
      return paused;
   }

   public boolean isGameWon() {
      return gameWon;
   }

   public void dropAlien() {
   }

   public boolean isOnBat(int x, int y) {
      return false;
   }

   private int getCameraX() {
      if (player == null) return 0;

      return clamp(player.getX() - VIEW_WIDTH / 2 + player.getWidth() / 2, 0, WORLD_WIDTH - VIEW_WIDTH);
   }

   private int getCameraY() {
      if (player == null) return 0;

      return clamp(player.getY() - VIEW_HEIGHT / 2 + player.getHeight() / 2, 0, WORLD_HEIGHT - VIEW_HEIGHT);
   }

   public int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(value, max));
   }

   private void updateElapsedTimer() {
      elapsedTimerFrames++;
   }

   private String formatTimer(int timerFrames) {
      int totalSeconds = Math.max(0, timerFrames) / TIMER_FRAMES_PER_SECOND;
      int minutes = totalSeconds / 60;
      int seconds = totalSeconds % 60;

      return String.format("%d:%02d", minutes, seconds);
   }
}
