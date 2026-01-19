package main.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

public class GrassBackground {

    private BufferedImage grassTile;

    public GrassBackground(String tileImageName) {
        grassTile = ImageLoader.load(tileImageName);
    }

    public void draw(Graphics2D g2d, int width, int height) {
        if (grassTile == null) return;

        int tileWidth = grassTile.getWidth();
        int tileHeight = grassTile.getHeight();

        for (int y = 0; y < height; y += tileHeight) {
            for (int x = 0; x < width; x += tileWidth) {
                g2d.drawImage(grassTile, x, y, null);
            }
        }
    }
}