package beng.kung.client.features.mining.mineshaftFinder;

import beng.kung.client.config.KungConfig;
import beng.kung.client.ui.Theme;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MineshaftFinder {

    private static final Logger LOGGER = LoggerFactory.getLogger(MineshaftFinder.class);

    public static void init() {
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
            if (KungConfig.MINESHAFT_FINDER.isActivated()) {
                Iterable<Entity> entities = Minecraft.getInstance().level.entitiesForRendering();
                for (Entity entity : entities) {
                    if (entity.hasCustomName()) {
                        if (entity.getCustomName()
                                .getString()
                                .contains(
                                        Minecraft.getInstance().player.getName().getString() + "'s Mineshaft Portal")) {

                            if (Minecraft.getInstance().crosshairPickEntity == entity) {
                                Gizmos.cuboid(entity.getBoundingBox(), GizmoStyle.stroke(Theme.COLOR_GREEN))
                                        .setAlwaysOnTop();
                            } else {
                                Gizmos.cuboid(entity.getBoundingBox(), GizmoStyle.stroke(Theme.COLOR_WHITE))
                                        .setAlwaysOnTop();
                            }
                            Camera cam = Minecraft.getInstance().gameRenderer.mainCamera();
                            Gizmos.line(
                                            cam.position()
                                                    .add(
                                                            cam.forwardVector().x(),
                                                            cam.forwardVector().y(),
                                                            cam.forwardVector().z()),
                                            entity.getBoundingBox().getCenter(),
                                            Theme.COLOR_GREEN)
                                    .setAlwaysOnTop();
                            LOGGER.info("found matching entity");
                        }
                    }
                }
            }
        });
    }
}
