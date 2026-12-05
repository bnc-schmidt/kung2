package beng.kung.client.features.chatCommands;

public class Time {
    public static final long SKYBLOCK_START_MILLIS = 1560275700000L;
    public static final long SKYBLOCK_START_SECONDS = 1560275700L;

    public static final long SKYBLOCK_YEAR_DURATION_MILLIS = 446400000;
    public static final long SKYBLOCK_YEAR_DURATION_SECONDS = 446400;
    public static final long SKYBLOCK_YEAR_DURATION_MINUTES = 7440;
    public static final long SKYBLOCK_YEAR_DURATION_HOURS = 124;

    public static final long SKYBLOCK_MONTH_DURATION_MILLIS = 37200000;
    public static final long SKYBLOCK_MONTH_DURATION_SECONDS = 37200;
    public static final long SKYBLOCK_MONTH_DURATION_MINUTES = 620;

    public static final long SKYBLOCK_DAY_DURATION_MILLIS = 1200000;
    public static final long SKYBLOCK_DAY_DURATION_SECONDS = 1200;
    public static final long SKYBLOCK_DAY_DURATION_MINUTES = 20;

    public static int getCurrentYear() {
        return (int) ((System.currentTimeMillis() - SKYBLOCK_START_MILLIS) / SKYBLOCK_YEAR_DURATION_MILLIS) + 1;
    }

    public static int getCurrentMonth() {
        float fractionInMonths = getFractionOfCurrentYear() * 12;
        return (int) (fractionInMonths) + 1;
    }

    public static int getCurrentDayOfMonth() {
        float fractionInDays = getFractionOfCurrentYear() * 372;
        fractionInDays %= 31;
        return (int) (fractionInDays) + 1;
    }

    public static int getCurrentDayOfYear() {
        float fractionInDays = getFractionOfCurrentYear() * 372;
        return (int) (fractionInDays) + 1;
    }

    private static long getSecondsSinceSkyblock() {
        return (System.currentTimeMillis() - SKYBLOCK_START_MILLIS) / 1000;
    }

    private static float getFractionOfCurrentYear() {
        long fractionOfCurrentYear = (getSecondsSinceSkyblock() % SKYBLOCK_YEAR_DURATION_SECONDS);
        return (float) fractionOfCurrentYear / SKYBLOCK_YEAR_DURATION_SECONDS;
    }
}
