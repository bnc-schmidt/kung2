package beng.kung.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InstanceTracker {
    public static final Logger LOGGER = LoggerFactory.getLogger(InstanceTracker.class);

    private static List<Runnable> instanceSubscribers = new ArrayList<>();

    public static void init() {
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> {
            notifySubscribers();
        });
    }

    public static void register(Runnable run) {
        instanceSubscribers.add(run);
    }

    public static void notifySubscribers() {
        for (Runnable r : instanceSubscribers) {
            try {
                r.run();
            } catch (Exception e) {
                LOGGER.error("Exception when trying to update instanceSubscriber.");
                LOGGER.error("Runnable: {}", r);
                LOGGER.error("", e);
            }
        }
    }
}
