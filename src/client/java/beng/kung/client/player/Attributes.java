package beng.kung.client.player;

public class Attributes {
    public static final int[] COMMON_THRESHOLDS = {1, 4, 9, 15, 22, 30, 40, 54, 72, 96};
    public static final int[] UNCOMMON_THRESHOLDS = {1, 3, 6, 10, 15, 21, 28, 36, 48, 64};
    public static final int[] RARE_THRESHOLDS = {1, 3, 6, 9, 13, 17, 22, 28, 36, 48};
    public static final int[] EPIC_THRESHOLDS = {1, 2, 4, 6, 9, 12, 16, 20, 25, 32};
    public static final int[] LEGENDARY_THRESHOLDS = {1, 2, 3, 5, 7, 9, 12, 15, 19, 24};

    /**
     *
     * @param shards
     * @param rarity the shard rarity: {@code 0} common, {@code 1} uncommon,
     *               {@code 2} rare, {@code 3} epic, {@code 4} legendary
     * @return
     */
    public static int getLevelFromShardCount(int shards, int rarity) {
        int[] thresholds;
        switch (rarity) {
            case 0:
                thresholds = COMMON_THRESHOLDS;
                break;
            case 1:
                thresholds = UNCOMMON_THRESHOLDS;
                break;
            case 2:
                thresholds = RARE_THRESHOLDS;
                break;
            case 3:
                thresholds = EPIC_THRESHOLDS;
                break;
            case 4:
                thresholds = LEGENDARY_THRESHOLDS;
                break;
            default:
                thresholds = null;
        }
        if (thresholds != null) {
            for (int i = 0; i < 10; i++) {
                if (shards < thresholds[i]) {
                    return i;
                }
            }
            return 10;
        }
        return 0;
    }
}
