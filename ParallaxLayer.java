import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class ParallaxLayer {
    private BufferedImage image;	// background image
    private float factor;      		// parallax factor p
    private int screenW;
    private int screenH;

    public ParallaxLayer(BufferedImage img, float factor, int screenW, int screenH) {
        this.image = img;
        this.factor = factor;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public void draw(Graphics2D g2, int cameraX, int cameraY) {

        // Compute parallaxed origin on screen

        double scale = Math.max((double) screenW / image.getWidth(), (double) screenH / image.getHeight());
        int drawWidth = (int) Math.ceil(image.getWidth() * scale);
        int drawHeight = (int) Math.ceil(image.getHeight() * scale);
        int originX = Math.round(cameraX * factor);
        int originY = Math.round(cameraY * factor);

        originX = originX % drawWidth;
        if (originX > 0) originX = originX - drawWidth;

        originY = Math.min(0, Math.max(screenH - drawHeight, originY));

        for (int x = originX; x < screenW; x = x + drawWidth) {
            g2.drawImage(image, x, originY, drawWidth, drawHeight, null);
        }

    }

}
