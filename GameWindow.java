import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class GameWindow extends JFrame implements KeyListener {

   private GamePanel gamePanel;
   private boolean leftHeld;
   private boolean rightHeld;
   private int lastHorizontalDirection;

   public GameWindow() {
      setTitle("Game Programming Project");

      gamePanel = new GamePanel();
      gamePanel.createGameEntities();
      gamePanel.addKeyListener(this);

      add(gamePanel);
      pack();
      setResizable(false);
      setLocationRelativeTo(null);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setVisible(true);

      SwingUtilities.invokeLater(() -> gamePanel.requestFocusInWindow());
   }

   public void keyPressed(KeyEvent e) {
      int keyCode = e.getKeyCode();

      if (gamePanel.isGameWon() && keyCode == KeyEvent.VK_SPACE) {
         System.exit(0);
      }

      if (keyCode == KeyEvent.VK_ESCAPE) {
         gamePanel.togglePaused();
         leftHeld = false;
         rightHeld = false;
         return;
      }

      if (gamePanel.isPaused()) return;

      if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
         if (!leftHeld) {
            lastHorizontalDirection = -1;
         }

         leftHeld = true;
         updateHorizontalMovement();
      }

      if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
         if (!rightHeld) {
            lastHorizontalDirection = 1;
         }

         rightHeld = true;
         updateHorizontalMovement();
      }

      if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_SPACE) {
         gamePanel.setJumping(true);
      }
   }

   public void keyReleased(KeyEvent e) {
      int keyCode = e.getKeyCode();

      if (gamePanel.isPaused()) return;

      if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
         leftHeld = false;

         if (rightHeld) {
            lastHorizontalDirection = 1;
         }

         updateHorizontalMovement();
      }

      if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
         rightHeld = false;

         if (leftHeld) {
            lastHorizontalDirection = -1;
         }

         updateHorizontalMovement();
      }

      if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_SPACE) {
         gamePanel.setJumping(false);
      }
   }

   public void keyTyped(KeyEvent e) {
   }

   private void updateHorizontalMovement() {
      gamePanel.setMovingLeft(leftHeld && (!rightHeld || lastHorizontalDirection == -1));
      gamePanel.setMovingRight(rightHeld && (!leftHeld || lastHorizontalDirection == 1));
   }
}
