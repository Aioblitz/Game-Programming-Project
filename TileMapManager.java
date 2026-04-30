import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class TileMapManager {

   private static final int GRASS_TOP_TILE = 0;
   private static final int DIRT_TILE = 16;
   private static final int STONE_TOP_TILE = 2;
   private static final int STONE_FILL_TILE = 18;
   private static final int DOOR_WIDTH = 48;
   private static final int DOOR_HEIGHT = 96;

   private BufferedImage worldTileset;

   public TileMapManager() {
      worldTileset = ImageManager.loadBufferedImage("Assets/images/world_tileset.png");
   }

   public LevelData createLevel(int levelNumber, int worldWidth, int worldHeight) {
      TileMap tileMap = new TileMap(worldTileset, worldWidth, worldHeight);
      LevelData levelData = new LevelData(tileMap);

      if (levelNumber == 1) {
         createLevelOne(levelData);
      }
      else {
         createLevelTwo(levelData);
      }

      return levelData;
   }

   private void createLevelOne(LevelData levelData) {
      TileMap tileMap = levelData.getTileMap();

      levelData.setPlayerStartPosition(new Point(80, 780));

      addGround(tileMap, new Rectangle(0, 816, 464, 84));
      addGround(tileMap, new Rectangle(656, 816, 592, 292));
      addGround(tileMap, new Rectangle(1408, 608, 192, 292));

      addPlatform(tileMap, new Rectangle(1080, 600, 85, 12));
      
      addTerrain(tileMap, new Rectangle(0, 0, 30, 812));
      addTerrain(tileMap, new Rectangle(200, 760, 120, 48));
      addTerrain(tileMap, new Rectangle(660, 0, 70, 700));
      addTerrain(tileMap, new Rectangle(850, 400, 150, 410));
      addTerrain(tileMap, new Rectangle(1165, 0, 85, 610));
      
      levelData.setSpeedCoinPosition(new Point(1100, 550));
      levelData.setDoor(new Rectangle(1510, 608-DOOR_HEIGHT, DOOR_WIDTH, DOOR_HEIGHT));
   }

   private void createLevelTwo(LevelData levelData) {
      TileMap tileMap = levelData.getTileMap();

      levelData.setPlayerStartPosition(new Point(32, 124));

      addGround(tileMap, new Rectangle(0, 816, 80, 84));
      addGround(tileMap, new Rectangle(200, 816, 200, 84));
      addGround(tileMap, new Rectangle(500, 648, 16, 252));
      addGround(tileMap, new Rectangle(650, 732, 80, 168));
      addGround(tileMap, new Rectangle(950, 748, 16, 152));
      addGround(tileMap, new Rectangle(1100, 764, 64, 136));
      addGround(tileMap, new Rectangle(1364, 764, 300, 136));

      addPlatform(tileMap, new Rectangle(0, 160, 96, 16));
      addPlatform(tileMap, new Rectangle(0, 480, 96, 48));
      addPlatform(tileMap, new Rectangle(48, 320, 112, 16));
      addPlatform(tileMap, new Rectangle(284, 700, 96, 16));
      addPlatform(tileMap, new Rectangle(684, 320, 64, 16));
      addPlatform(tileMap, new Rectangle(748, 400, 64, 16));


      addTerrain(tileMap, new Rectangle(160, 0, 80, 560));
      addTerrain(tileMap, new Rectangle(332, 480, 48, 220));
      addTerrain(tileMap, new Rectangle(332, 480, 832, 48));
      addTerrain(tileMap, new Rectangle(460, 0, 64, 332));
      addTerrain(tileMap, new Rectangle(620, 150, 64, 320));
      addTerrain(tileMap, new Rectangle(812, 0, 64, 416));
      addTerrain(tileMap, new Rectangle(1036, 160, 128, 320));
      addTerrain(tileMap, new Rectangle(1364, 0, 236, 416));

      levelData.setDoor(new Rectangle(1510, 748-DOOR_HEIGHT, DOOR_WIDTH, DOOR_HEIGHT));
      levelData.setDefeatCoinPosition(new Point(670, 685));

      levelData.setSpeedCoinPosition(new Point(50, 760));
      levelData.setSpeedCoinPosition(new Point(770, 200));
      levelData.setSpeedCoinPosition(new Point(1000, 200));

      levelData.addSpikePlacement(new Rectangle(152, 520, 8, 40), false);
      levelData.addSpikePlacement(new Rectangle(384, 660, 8, 45), true);
      levelData.addSpikePlacement(new Rectangle(526, 648, 8, 45), true);
      levelData.addSpikePlacement(new Rectangle(936, 748, 8, 45), false);
      levelData.addSpikePlacement(new Rectangle(976, 748, 8, 45), true);
      levelData.addSpikePlacement(new Rectangle(1168, 160, 8, 45), true);
      levelData.addSpikePlacement(new Rectangle(1352, 368, 8, 45), false);
   }

   private void addGround(TileMap tileMap, Rectangle area) {
      tileMap.fillRectPixels(area, GRASS_TOP_TILE, DIRT_TILE, true);
   }

   private void addPlatform(TileMap tileMap, Rectangle area) {
      tileMap.fillRectPixels(area, STONE_TOP_TILE, STONE_FILL_TILE, true);
   }

   private void addTerrain(TileMap tileMap, Rectangle area) {
      tileMap.fillRectPixels(area, STONE_FILL_TILE, STONE_FILL_TILE, true);
   }

   private void addDecoration(TileMap tileMap, int tileX, int tileY, int tileIndex) {
      tileMap.setTile(tileX, tileY, tileIndex, false);
   }

}
