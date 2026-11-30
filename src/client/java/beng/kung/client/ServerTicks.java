package beng.kung.client;

public class ServerTicks {
    private static volatile long ticks;

    public static void onTick() {
        ServerTicks.ticks++;
    }

    public static long getTicks() {
        return ServerTicks.ticks;
    }
}
