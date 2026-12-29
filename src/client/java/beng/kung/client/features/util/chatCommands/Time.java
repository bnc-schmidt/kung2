package beng.kung.client.features.util.chatCommands;

import java.time.Duration;
import java.time.Instant;

public class Time {
    public static final Instant SKYBLOCK_START = Instant.ofEpochMilli(1560275700000L);

    public static final Duration SKYBLOCK_YEAR = Duration.ofMillis(446400000);
    public static final Duration SKYBLOCK_MONTH = Duration.ofMillis(37200000);
    public static final Duration SKYBLOCK_DAY = Duration.ofMillis(1200000);

    public static int getCurrentYear() {
        return (int) (Duration.between(SKYBLOCK_START, Instant.now()).dividedBy(SKYBLOCK_YEAR)) + 1;
    }

    public static int getCurrentMonth() {
        return (int) (getDurationSinceSkyblock().dividedBy(SKYBLOCK_MONTH)) % 12 + 1;
    }

    public static int getCurrentDayOfYear() {
        return (int) (getDurationSinceSkyblock().dividedBy(SKYBLOCK_DAY)) % 372 + 1;
    }

    public static int getCurrentDayOfMonth() {
        return (int) (getDurationSinceSkyblock().dividedBy(SKYBLOCK_DAY)) % 31 + 1;
    }

    private static Duration getDurationSinceSkyblock() {
        return Duration.between(SKYBLOCK_START, Instant.now());
    }

    public static Instant getInstantFromYear(int year) {
        return SKYBLOCK_START.plus(SKYBLOCK_YEAR.multipliedBy(year - 1));
    }

    public static String getTimeUntil(Instant end) {
        Duration timeLeft = Duration.between(Instant.now(), end);
        if (timeLeft.toDays() > 10) {
            return timeLeft.toDays() + "d";
        } else if (timeLeft.toDays() > 0) {
            return timeLeft.toDays() + "d" + timeLeft.toHoursPart() + "h";
        } else if (timeLeft.toHours() > 0) {
            return timeLeft.toHours() + "h" + timeLeft.toMinutesPart() + "m";
        } else if (timeLeft.toMinutes() > 0) {
            return timeLeft.toMinutes() + "m";
        } else {
            return "<1m";
        }
    }
}
