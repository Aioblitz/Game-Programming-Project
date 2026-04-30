import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class TileMap {

   public static final int EMPTY_TILE = -1;
   public static final int TILE_SIZE = 16;

   private BufferedImage tileset;
   private int tilesetColumns;
   private int widthTiles;
   private int heightTiles;
   private int[][] tiles;
   private boolean[][] solidTiles;

   public TileMap(BufferedImage tileset, int worldWidth, int worldHeight) {
      this.tileset = tileset;
      tilesetColumns = tileset.getWidth() / TILE_SIZE;
      widthTiles = (worldWidth + TILE_SIZE - 1) / TILE_SIZE;
      heightTiles = (worldHeight + TILE_SIZE - 1) / TILE_SIZE;
      tiles = new int[heightTiles][widthTiles];
      solidTiles = new boolean[heightTiles][widthTiles];

      clear();
   }

   public void clear() {
      for (int y = 0; y < heightTiles; y++) {
         for (int x = 0; x < widthTiles; x++) {
            tiles[y][x] = EMPTY_TILE;
            solidTiles[y][x] = false;
         }
      }
   }

   public void setTile(int tileX, int tileY, int tileIndex, boolean solid) {
      if (!isInBounds(tileX, tileY)) return;

      tiles[tileY][tileX] = tileIndex;
      solidTiles[tileY][tileX] = solid;
   }

   public void fillRectPixels(Rectangle area, int topTile, int fillTile, boolean solid) {
      int startX = pixelsToTiles(area.x);
      int startY = pixelsToTiles(area.y);
      int endX = pixelsToTiles(area.x + area.width - 1);
      int endY = pixelsToTiles(area.y + area.height - 1);

      for (int y = startY; y <= endY; y++) {
         for (int x = startX; x <= endX; x++) {
            int tileIndex = y == startY ? topTile : fillTile;
            setTile(x, y, tileIndex, solid);
         }
      }
   }

   public List<Rectangle> createSolidRectangles() {
      List<Rectangle> solids = new ArrayList<Rectangle>();

      for (int y = 0; y < heightTiles; y++) {
         int x = 0;

         while (x < widthTiles) {
            if (!solidTiles[y][x]) {
               x++;
               continue;
            }

            int startX = x;

            while (x < widthTiles && solidTiles[y][x]) {
               x++;
            }

            solids.add(new Rectangle(
               tilesToPixels(startX),
               tilesToPixels(y),
               tilesToPixels(x - startX),
               TILE_SIZE
            ));
         }
      }

      return solids;
   }

   public void draw(Graphics2D g2, int cameraX, int cameraY, int viewWidth, int viewHeight) {
      int firstTileX = Math.max(0, pixelsToTiles(cameraX));
      int firstTileY = Math.max(0, pixelsToTiles(cameraY));
      int lastTileX = Math.min(widthTiles - 1, pixelsToTiles(cameraX + viewWidth) + 1);
      int lastTileY = Math.min(heightTiles - 1, pixelsToTiles(cameraY + viewHeight) + 1);

      for (int y = firstTileY; y <= lastTileY; y++) {
         for (int x = firstTileX; x <= lastTileX; x++) {
            int tileIndex = tiles[y][x];

            if (tileIndex != EMPTY_TILE) {
               drawTile(g2, tileIndex, tilesToPixels(x) - cameraX, tilesToPixels(y) - cameraY);
            }
         }
      }
   }

   private void drawTile(Graphics2D g2, int tileIndex, int screenX, int screenY) {
      int sourceX = (tileIndex % tilesetColumns) * TILE_SIZE;
      int sourceY = (tileIndex / tilesetColumns) * TILE_SIZE;

      g2.drawImage(
         tileset,
         screenX,
         screenY,
         screenX + TILE_SIZE,
         screenY + TILE_SIZE,
         sourceX,
         sourceY,
         sourceX + TILE_SIZE,
         sourceY + TILE_SIZE,
         null
      );
   }

   private boolean isInBounds(int tileX, int tileY) {
      return tileX >= 0 && tileX < widthTiles && tileY >= 0 && tileY < heightTiles;
   }

   public static int pixelsToTiles(int pixels) {
      return (int) Math.floor((double) pixels / TILE_SIZE);
   }

   public static int tilesToPixels(int tiles) {
      return tiles * TILE_SIZE;
   }
}
