package main.ui;

import main.model.Bed;

import java.awt.*;

public class BedGrid {

    private static final int COLS = 4;
    private static final int ROWS = 2;
    private static final int TOTAL_BEDS = COLS * ROWS;

    private Bed[] beds;
    private Rectangle[] bedRectangles;

    private int bedWidth = 120;
    private int bedHeight = 120;
    private int startX = 0;
    private int startY = 100;
    private int gap = 30;

    public BedGrid(Bed[] beds) {
        this.beds = beds;
        this.bedRectangles = new Rectangle[TOTAL_BEDS];
    }

    public void updateLayout(int panelWidth, int panelHeight) {
        int totalGridWidth = COLS * bedWidth + (COLS - 1) * gap;

        startX = (panelWidth - totalGridWidth) / 2;

        int totalGridHeight = ROWS * bedHeight + (ROWS - 1) * gap;
        startY = (panelHeight - totalGridHeight) / 2;

        if (startY < 50) startY = 50;

        for (int i = 0; i < TOTAL_BEDS; i++) {
            int row = i / COLS;
            int col = i % COLS;
            int x = startX + col * (bedWidth + gap);
            int y = startY + row * (bedHeight + gap);

            if (bedRectangles[i] == null) {
                bedRectangles[i] = new Rectangle(x, y, bedWidth, bedHeight);
            } else {
                bedRectangles[i].setBounds(x, y, bedWidth, bedHeight);
            }
        }
    }

    public int findBedAt(int x, int y) {
        for (int i = 0; i < TOTAL_BEDS; i++) {
            if (bedRectangles[i] != null && bedRectangles[i].contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    public void draw(Graphics2D g2d, BedRenderer bedRenderer) {
        bedRenderer.setBedSize(bedWidth, bedHeight);

        for (int i = 0; i < TOTAL_BEDS; i++) {
            if (bedRectangles[i] != null) {
                Rectangle rect = bedRectangles[i];
                bedRenderer.drawBed(g2d, beds[i],
                        rect.x, rect.y, rect.width, rect.height, i);
            }
        }
    }

    public int getBedWidth() { return bedWidth; }
    public int getBedHeight() { return bedHeight; }
    public int getGap() { return gap; }
    public int getTotalBeds() { return TOTAL_BEDS; }
}