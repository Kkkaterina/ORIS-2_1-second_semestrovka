package main.ui;

import main.model.Bed;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class BedRenderer {

    private BufferedImage bedImage;
    private BufferedImage waterDropIcon;
    private Map<String, BufferedImage> vegetableImages;

    private final Color WATER_BAR_FILL = new Color(64, 164, 255);
    private final Color WATER_BAR_EMPTY = new Color(220, 220, 220, 150);

    private final Color SELECTED_BORDER = new Color(255, 215, 0);

    private int bedWidth = 120;
    private int bedHeight = 120;

    private int selectedBed = -1;

    public BedRenderer() {
        loadImages();
    }

    public void setBedSize(int width, int height) {
        this.bedWidth = width;
        this.bedHeight = height;
    }

    private void loadImages() {
        bedImage = ImageLoader.load("bed.png");
        waterDropIcon = ImageLoader.load("water_drop.png");

        vegetableImages = new HashMap<>();

        vegetableImages.put("CORN_1", ImageLoader.load("corn1.png"));
        vegetableImages.put("CORN_2", ImageLoader.load("corn2.png"));
        vegetableImages.put("CORN_3", ImageLoader.load("corn3.png"));
        vegetableImages.put("CORN_4", ImageLoader.load("corn4.png"));
        vegetableImages.put("PEAS_1", ImageLoader.load("peas1.png"));
        vegetableImages.put("PEAS_2", ImageLoader.load("peas2.png"));
        vegetableImages.put("PEAS_3", ImageLoader.load("peas3.png"));
        vegetableImages.put("PEAS_4", ImageLoader.load("peas4.png"));
        vegetableImages.put("CABBAGE_1", ImageLoader.load("cabbage1.png"));
        vegetableImages.put("CABBAGE_2", ImageLoader.load("cabbage2.png"));
        vegetableImages.put("CABBAGE_3", ImageLoader.load("cabbage3.png"));
        vegetableImages.put("CABBAGE_4", ImageLoader.load("cabbage4.png"));
    }

    public void drawBed(Graphics2D g2d, Bed bed, int x, int y, int width, int height, int bedIndex) {

        drawBedBase(g2d, x, y, width, height);

        if (!bed.isEmpty()) {
            drawVegetable(g2d, bed, x, y, width, height);
        }
        drawWaterBar(g2d, bed, x, y, width, height);
        if (bedIndex == selectedBed) {
            drawSelectionBorder(g2d, x, y, width, height);
        }
    }


    private void drawBedBase(Graphics2D g2d, int x, int y, int width, int height) {
        if (bedImage != null) {
            g2d.drawImage(bedImage, x, y, width, height, null);
        } else {
            g2d.setColor(new Color(139, 69, 19));
        }
    }

    private void drawVegetable(Graphics2D g2d, Bed bed, int x, int y, int width, int height) {
        String key = bed.getVegetableType().name() + "_" + bed.getStage();
        BufferedImage vegImage = vegetableImages.get(key);

        if (vegImage != null) {
            g2d.drawImage(vegImage, x, y, width, height, null);

            if (bed.isNeedsWater() && waterDropIcon != null) {

                int iconSize = Math.min(25, width / 4);
                g2d.drawImage(waterDropIcon,
                        x + width - iconSize - 5, y + 5,
                        iconSize, iconSize, null);
            }
        } else {
            return;
        }
    }


    private void drawWaterBar(Graphics2D g2d, Bed bed, int x, int y, int width, int height) {
        int barHeight = 12;
        int barY = y + height + 10;

        if (bed.isEmpty()) {
            g2d.setColor(WATER_BAR_EMPTY);
            g2d.fillRect(x, barY, width, barHeight);

            g2d.setColor(Color.DARK_GRAY);
            g2d.setStroke(new BasicStroke(1f));
            g2d.drawRect(x, barY, width, barHeight);

            g2d.setColor(Color.DARK_GRAY);
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            String status = "Пусто";
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(status);
            g2d.drawString(status, x + (width - textWidth) / 2, barY + barHeight - 3);
        } else {
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.fillRect(x, barY, width, barHeight);

            g2d.setColor(Color.DARK_GRAY);
            g2d.setStroke(new BasicStroke(1f));
            g2d.drawRect(x, barY, width, barHeight);

            if (!bed.isNeedsWater()) {
                g2d.setColor(WATER_BAR_FILL);
                g2d.fillRect(x + 2, barY + 2, width - 4, barHeight - 4);
            }

            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            String status = bed.isNeedsWater() ? "Нужна вода" : "Полито";
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(status);
            g2d.drawString(status, x + (width - textWidth) / 2, barY + barHeight - 3);
        }
    }

    private void drawSelectionBorder(Graphics2D g2d, int x, int y, int width, int height) {
        g2d.setColor(SELECTED_BORDER);
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawRoundRect(x - 2, y - 2, width + 4, height + 4, 20, 20);
    }


    public void setSelectedBed(int selectedBed) { this.selectedBed = selectedBed; }
}