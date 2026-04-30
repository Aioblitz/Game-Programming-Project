import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class LevelData {

   private TileMap tileMap;
   private Rectangle door;
   private Point playerStartPosition;
   private List<Point> speedCoinPositions;
   private Point defeatCoinPosition;
   private List<SpikePlacement> spikePlacements;

   public LevelData(TileMap tileMap) {
      this.tileMap = tileMap;
      speedCoinPositions = new ArrayList<Point>();
      spikePlacements = new ArrayList<SpikePlacement>();
   }

   public TileMap getTileMap() {
      return tileMap;
   }

   public Rectangle getDoor() {
      return door;
   }

   public void setDoor(Rectangle door) {
      this.door = door;
   }

   public Point getPlayerStartPosition() {
      return playerStartPosition;
   }

   public void setPlayerStartPosition(Point playerStartPosition) {
      this.playerStartPosition = playerStartPosition;
   }

   public Point getSpeedCoinPosition() {
      if (speedCoinPositions.isEmpty()) return null;

      return speedCoinPositions.get(0);
   }

   public void setSpeedCoinPosition(Point speedCoinPosition) {
      addSpeedCoinPosition(speedCoinPosition);
   }

   public List<Point> getSpeedCoinPositions() {
      return speedCoinPositions;
   }

   public void addSpeedCoinPosition(Point speedCoinPosition) {
      speedCoinPositions.add(speedCoinPosition);
   }

   public Point getDefeatCoinPosition() {
      return defeatCoinPosition;
   }

   public void setDefeatCoinPosition(Point defeatCoinPosition) {
      this.defeatCoinPosition = defeatCoinPosition;
   }

   public List<SpikePlacement> getSpikePlacements() {
      return spikePlacements;
   }

   public void addSpikePlacement(Rectangle bounds, boolean pointsRight) {
      spikePlacements.add(new SpikePlacement(bounds, pointsRight));
   }
}
