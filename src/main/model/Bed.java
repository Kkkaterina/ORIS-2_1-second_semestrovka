package main.model;

public class Bed {

    private VegetableType vegetableType;

    private int stage;

    private boolean needsWater;

    private long lastStageTime;

    public Bed() {
        this.vegetableType = null;
        this.stage = 0;
        this.needsWater = false;
        this.lastStageTime = System.currentTimeMillis();
    }

    public boolean isEmpty() {
        return vegetableType == null;
    }

    public void plant(VegetableType type) {
        this.vegetableType = type;
        this.stage = 1;
        this.needsWater = false;
        this.lastStageTime = System.currentTimeMillis();
    }

    public void water() {
        needsWater = false;
    }

    public void nextStage() {
        if (stage < 4) {
            stage++;
            needsWater = true;
            lastStageTime = System.currentTimeMillis();
        }
    }

    public void harvest() {
        vegetableType = null;
        stage = 0;
        needsWater = false;
        lastStageTime = System.currentTimeMillis();
    }

    public void setState(VegetableType type, int stage, boolean needsWater) {
        this.vegetableType = type;
        this.stage = stage;
        this.needsWater = needsWater;
        this.lastStageTime = System.currentTimeMillis();
    }
    public void setLastStageTime(long time) {
        this.lastStageTime = time;
    }


    public VegetableType getVegetableType() { return vegetableType; }
    public int getStage() { return stage; }
    public boolean isNeedsWater() { return !isEmpty() && needsWater; }
    public long getLastStageTime() { return lastStageTime; }
}