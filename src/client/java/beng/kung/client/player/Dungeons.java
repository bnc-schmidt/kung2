package beng.kung.client.player;

public class Dungeons {
    public static final long[] CATA_LEVEL_THRESHOLDS_ACCUMULATED = {
        0L,
        50L,
        125L,
        235L,
        395L,
        625L,
        955L,
        1_425L,
        2_095L,
        3_045L,
        4_385L,
        6_275L,
        8_940L,
        12_700L,
        17_960L,
        25_340L,
        35_640L,
        50_040L,
        70_040L,
        97_640L,
        135_640L,
        188_140L,
        259_640L,
        356_640L,
        488_640L,
        668_640L,
        911_640L,
        1_239_640L,
        1_684_640L,
        2_284_640L,
        3_084_640L,
        4_149_640L,
        5_559_640L,
        7_459_640L,
        9_959_640L,
        13_259_640L,
        17_559_640L,
        23_159_640L,
        30_359_640L,
        39_559_640L,
        51_559_640L,
        66_559_640L,
        85_559_640L,
        109_559_640L,
        139_559_640L,
        177_559_640L,
        225_559_640L,
        285_559_640L,
        360_559_640L,
        453_559_640L,
        569_809_640L
    };
    public static final long[] BASE_EXP_PER_RUN = {
        55, 110, 220, 560, 1420, 2400, 4880, 28000, 15000, 20000, 35000, 55000, 70000, 100000, 300000
    };

    public static long getXPNeededForLevel(int levelGoal) {
        return (levelGoal <= 50)
                ? CATA_LEVEL_THRESHOLDS_ACCUMULATED[levelGoal]
                : CATA_LEVEL_THRESHOLDS_ACCUMULATED[50] + (levelGoal - 50) * 200_000_000L;
    }
}
