package main.model;

import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GrowthMechanic {

    private Bed[] beds;
    private Timer growthTimer;
    private Runnable onStateChanged;
    private static final long GROWTH_TIME = 10000;

    public GrowthMechanic(Bed[] beds, Runnable onStateChanged) {
        this.beds = beds;
        this.onStateChanged = onStateChanged;
    }

    public void start() {
        if (growthTimer != null && growthTimer.isRunning()) {
            return;
        }
        growthTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGrowth();
            }
        });
        growthTimer.start();
        System.out.println("Рост идет");
    }
    public void stop() {
        if (growthTimer != null) {
            growthTimer.stop();
            System.out.println("Рост остановлен");
        }
    }

    private void updateGrowth() {
        long currentTime = System.currentTimeMillis();
        boolean stateChanged = false;

        for (int i = 0; i < beds.length; i++) {
            Bed bed = beds[i];

            if (bed.isEmpty() || bed.getStage() >= 4) {
                continue;
            }

            long timeSinceLastStage = currentTime - bed.getLastStageTime();

            if (timeSinceLastStage >= GROWTH_TIME && !bed.isNeedsWater()) {
                bed.nextStage();
                stateChanged = true;
            }
        }

        if (stateChanged && onStateChanged != null) {
            onStateChanged.run();
        }
    }

    public void resetGrowthTimers() {
        long currentTime = System.currentTimeMillis();
        for (Bed bed : beds) {
            if (!bed.isEmpty()) {
                bed.setLastStageTime(currentTime);
            }
        }
    }


}