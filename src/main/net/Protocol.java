package main.net;

import main.model.Bed;
import main.model.VegetableType;

public class Protocol {

    public static final String CMD_PLANT = "PLANT";
    public static final String CMD_WATER = "WATER";
    public static final String CMD_HARVEST = "HARVEST";
    public static final String CMD_STATE = "STATE";
    public static final String CMD_PLAYER_JOINED = "PLAYER_JOINED";

    public static final char DELIM_BED = ';';
    public static final char DELIM_FIELD = ',';

    public static String createPlayerJoinedMessage(String playerName) {
        return CMD_PLAYER_JOINED + " " + playerName;
    }

    public static boolean isPlayerJoinedMessage(String message) {
        return message != null && message.startsWith(CMD_PLAYER_JOINED);
    }

    public static String extractPlayerName(String message) {
        if (isPlayerJoinedMessage(message)) {
            return message.substring(CMD_PLAYER_JOINED.length() + 1);
        }
        return "";
    }

    public static String createPlantMessage(int bedIndex, VegetableType vegetableType) {
        return CMD_PLANT + " " + bedIndex + " " + vegetableType.name();
    }

    public static String createWaterMessage(int bedIndex) {
        return CMD_WATER + " " + bedIndex;
    }

    public static String createHarvestMessage(int bedIndex) {
        return CMD_HARVEST + " " + bedIndex;
    }


    public static String[] parseMessage(String message) {
        return message.split(" ");
    }

    public static String encodeState(Bed[] beds) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < beds.length; i++) {
            Bed bed = beds[i];

            if (bed.isEmpty()) { sb.append("EMPTY"); } else {
                sb.append(bed.getVegetableType().name());
            }
            sb.append(DELIM_FIELD)
                    .append(bed.getStage())
                    .append(DELIM_FIELD)
                    .append(bed.isNeedsWater());
            if (i < beds.length - 1) {
                sb.append(DELIM_BED);
            }
        }

        return CMD_STATE + " " + sb.toString();
    }


    public static void decodeAndApplyState(String stateData, Bed[] beds) {
        if (stateData == null || stateData.isEmpty()) {
            return;
        }

        String[] bedsData = stateData.split(String.valueOf(DELIM_BED));

        for (int i = 0; i < Math.min(beds.length, bedsData.length); i++) {
            String[] parts = bedsData[i].split(String.valueOf(DELIM_FIELD));

            if (parts[0].equals("EMPTY")) {
                if (!beds[i].isEmpty()) {
                    beds[i] = new Bed();
                }
            } else {
                try {
                    VegetableType type = VegetableType.valueOf(parts[0]);
                    int stage = Integer.parseInt(parts[1]);
                    boolean needsWater = Boolean.parseBoolean(parts[2]);

                    Bed newBed = new Bed();
                    newBed.plant(type);

                    while (newBed.getStage() < stage) {
                        newBed.nextStage();
                    }

                    if (!needsWater) {
                        newBed.water();
                    }

                    newBed.setLastStageTime(System.currentTimeMillis()); //синхронизация времени
                    beds[i] = newBed;

                } catch (IllegalArgumentException e) {
                    System.err.println("Грядка: Ошибка " + i + ": " + e.getMessage());
                }
            }
        }
    }

    public static boolean isStateMessage(String message) {
        return message != null && message.startsWith(CMD_STATE);
    }

    public static String extractStateData(String message) {
        if (isStateMessage(message)) {
            return message.substring(CMD_STATE.length() + 1);
        }
        return "";
    }
}