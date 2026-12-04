package beng.kung.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerTicks {
    public static final Logger LOGGER = LoggerFactory.getLogger(ServerTicks.class);
    private static volatile long ticks;

    public static void onTick() {
        ServerTicks.ticks++;
    }

    public static long getTicks() {
        return ServerTicks.ticks;
    }
}
