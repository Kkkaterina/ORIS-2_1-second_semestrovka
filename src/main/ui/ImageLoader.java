package main.ui;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageLoader {
    private static final String IMAGE_PATH = "img/";

    public static BufferedImage load(String fileName) {
        try {
            return ImageIO.read(new File(IMAGE_PATH + fileName));
        } catch (IOException e) {
            System.err.println("Не удалось загрузить изображение: " + fileName);
            return null;
        }
    }
}