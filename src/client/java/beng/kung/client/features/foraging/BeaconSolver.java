package beng.kung.client.features.foraging;

import beng.kung.client.ServerTicks;
import beng.kung.client.config.KungConfig;
import beng.kung.client.mixins.AbstractContainerScreenMixin;
import beng.kung.client.ui.Theme;
import beng.kung.client.util.ItemHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.ExtractItemDecorationsCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BeaconSolver {

    private static final Logger LOGGER = LoggerFactory.getLogger(BeaconSolver.class);
    private static final int[] MATCH_THE_BEAT = new int[] {10, 11, 12, 13, 14, 15, 16};
    private static final int[] CHANGE_THE_BEAT = new int[] {28, 29, 30, 31, 32, 33, 34};
    private static final int COLOR = 46, SPEED = 48, PITCH = 50, PAUSE = 52;
    private static int lastPosition = -1;
    private static long lastMoveTick = -1;
    private static final List<Item> BEACON_COLORS = Arrays.asList(
            Items.STAINED_GLASS_PANE.white(),
            Items.STAINED_GLASS_PANE.orange(),
            Items.STAINED_GLASS_PANE.magenta(),
            Items.STAINED_GLASS_PANE.lightBlue(),
            Items.STAINED_GLASS_PANE.yellow(),
            Items.STAINED_GLASS_PANE.lime(),
            Items.STAINED_GLASS_PANE.pink(),
            Items.STAINED_GLASS_PANE.cyan(),
            Items.STAINED_GLASS_PANE.purple(),
            Items.STAINED_GLASS_PANE.blue(),
            Items.STAINED_GLASS_PANE.brown(),
            Items.STAINED_GLASS_PANE.green(),
            Items.STAINED_GLASS_PANE.red());
    private static List<Integer> moveTicks = new ArrayList<>();
    private static float averageSpeed = 0;
    private static boolean correctSpeed = false;
    private static int colorChangeAmount = 0;
    private static String targetPitch = "";
    private static boolean correctPitch = false;

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (KungConfig.BEACON_SOLVER.isActivated()) {
                if (screen instanceof ContainerScreen beaconInterface) {
                    if (screen.getTitle().getString().equals("Tune Frequency")) {
                        lastPosition = -1;
                        lastMoveTick = -1;
                        moveTicks = new ArrayList<>();
                        averageSpeed = 0;
                        correctSpeed = false;
                        colorChangeAmount = 0;
                        targetPitch = "";
                        ScreenEvents.afterTick(screen).register(screen1 -> {
                            Item target = null;
                            Item current = null;
                            for (Integer slot : MATCH_THE_BEAT) {
                                ItemStack itemInSlot =
                                        beaconInterface.getMenu().getContainer().getItem(slot);
                                if (BEACON_COLORS.contains(itemInSlot.getItem())) {
                                    target = itemInSlot.getItem();
                                    if (lastPosition == -1 || lastPosition != slot) {
                                        lastPosition = slot;
                                        if (lastMoveTick != -1) {
                                            moveTicks.add((int) (ServerTicks.getTicks() - lastMoveTick));
                                            int sum = 0;
                                            for (Integer i : moveTicks) {
                                                sum += i;
                                            }
                                            averageSpeed = 1f * sum / moveTicks.size();
                                        }
                                        lastMoveTick = ServerTicks.getTicks();
                                        LOGGER.info(slot + " contains the target. Average speed: " + averageSpeed
                                                + ", Move tick: " + lastMoveTick);
                                    }
                                }
                            }
                            for (Integer slot : CHANGE_THE_BEAT) {
                                Item itemInSlot = beaconInterface
                                        .getMenu()
                                        .getContainer()
                                        .getItem(slot)
                                        .getItem();
                                if (BEACON_COLORS.contains(itemInSlot)) {
                                    current = itemInSlot;
                                }
                            }
                            int difference = BEACON_COLORS.indexOf(target) - BEACON_COLORS.indexOf(current);
                            colorChangeAmount = (((difference + 6) % 13 + 13) % 13) - 6;
                        });

                        ScreenEvents.afterBackground(screen)
                                .register((screen1, graphics, mouseX, mouseY, tickProgress) -> {
                                    if (correctSpeed) {
                                        Slot speedSlot = ((ContainerScreen) screen)
                                                .getMenu()
                                                .getSlot(SPEED);
                                        int x = ((AbstractContainerScreenMixin) screen).leftPos() + speedSlot.x;
                                        int y = ((AbstractContainerScreenMixin) screen).topPos() + speedSlot.y;
                                        graphics.fill(x, y, x + 16, y + 16, Theme.COLOR_GREEN);
                                    }
                                    if (colorChangeAmount == 0) {
                                        Slot colorSlot = ((ContainerScreen) screen)
                                                .getMenu()
                                                .getSlot(COLOR);
                                        int x = ((AbstractContainerScreenMixin) screen).leftPos() + colorSlot.x;
                                        int y = ((AbstractContainerScreenMixin) screen).topPos() + colorSlot.y;
                                        graphics.fill(x, y, x + 16, y + 16, Theme.COLOR_GREEN);
                                    }
                                    if (correctPitch) {
                                        Slot pitchSlot = ((ContainerScreen) screen)
                                                .getMenu()
                                                .getSlot(PITCH);
                                        int x = ((AbstractContainerScreenMixin) screen).leftPos() + pitchSlot.x;
                                        int y = ((AbstractContainerScreenMixin) screen).topPos() + pitchSlot.y;
                                        graphics.fill(x, y, x + 16, y + 16, Theme.COLOR_GREEN);
                                    }
                                });
                    }
                }
            }
        });

        ExtractItemDecorationsCallback.EVENT.register((graphics, font, stack, x, y) -> {
            if (KungConfig.BEACON_SOLVER.isActivated()) {
                Screen screen = Minecraft.getInstance().gui.screen();
                if (screen instanceof ContainerScreen beaconScreen) {
                    if (screen.getTitle().getString().equals("Tune Frequency")) {
                        if (stack == beaconScreen.getMenu().getContainer().getItem(SPEED) && averageSpeed != 0) {
                            int currentSpeed = Integer.parseInt(ItemHelper.getFromLore(
                                    beaconScreen.getMenu().getContainer().getItem(SPEED), "Current speed: "));
                            int difference = ((6 - Math.round(averageSpeed) / 10) - currentSpeed);
                            difference = (((difference + 2) % 5 + 5) % 5) - 2;
                            if (difference == 0) {
                                correctSpeed = true;
                            } else {
                                correctSpeed = false;
                                Component clickAmount = Component.literal(difference + "");
                                graphics.text(
                                        Minecraft.getInstance().font,
                                        clickAmount,
                                        x + 17 - Minecraft.getInstance().font.width(clickAmount),
                                        y + 9,
                                        Theme.COLOR_WHITE);
                            }
                        } else if (stack
                                == beaconScreen.getMenu().getContainer().getItem(COLOR)) {
                            if (colorChangeAmount != 0) {
                                Component clickAmount = Component.literal(colorChangeAmount + "");
                                graphics.text(
                                        Minecraft.getInstance().font,
                                        clickAmount,
                                        x + 17 - Minecraft.getInstance().font.width(clickAmount),
                                        y + 9,
                                        Theme.COLOR_WHITE);
                            }
                        } else if (stack
                                == beaconScreen.getMenu().getContainer().getItem(PITCH)) {
                            String pitch = ItemHelper.getFromLore(
                                    beaconScreen.getMenu().getContainer().getItem(PITCH), "Current pitch: ");
                            if (!pitch.isEmpty()) {
                                int clickAmountNumber = 0;
                                correctPitch = false;
                                switch (targetPitch) {
                                    case "Low":
                                        if (pitch.equals("Normal")) {
                                            clickAmountNumber = -1;
                                        } else if (pitch.equals("High")) {
                                            clickAmountNumber = 1;
                                        } else {
                                            correctPitch = true;
                                        }
                                        break;
                                    case "Normal":
                                        if (pitch.equals("Low")) {
                                            clickAmountNumber = 1;
                                        } else if (pitch.equals("High")) {
                                            clickAmountNumber = -1;
                                        } else {
                                            correctPitch = true;
                                        }
                                        break;
                                    case "High":
                                        if (pitch.equals("Low")) {
                                            clickAmountNumber = -1;
                                        } else if (pitch.equals("Normal")) {
                                            clickAmountNumber = 1;
                                        } else {
                                            correctPitch = true;
                                        }
                                        break;
                                }
                                if (clickAmountNumber != 0) {
                                    Component clickAmount = Component.literal(clickAmountNumber + "");
                                    graphics.text(
                                            Minecraft.getInstance().font,
                                            clickAmount,
                                            x
                                                    + 17
                                                    - Minecraft.getInstance()
                                                            .font
                                                            .width(clickAmount),
                                            y + 9,
                                            Theme.COLOR_WHITE);
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    public static void recieveSound(ClientboundSoundPacket packet) {
        if (KungConfig.BEACON_SOLVER.isActivated()) {
            Screen screen = Minecraft.getInstance().gui.screen();
            if (screen instanceof ContainerScreen beaconScreen) {
                if (screen.getTitle().getString().equals("Tune Frequency")) {
                    if (packet.getSound().value().location()
                            == SoundEvents.NOTE_BLOCK_BASS.value().location()) {
                        float pitch = packet.getPitch();
                        String lore = ItemHelper.getFromLore(
                                beaconScreen.getMenu().getContainer().getItem(PITCH), "Current pitch: ");
                        if (lore.isEmpty()) return;
                        switch (lore) {
                            case "Low":
                                if (pitch != 0.0952381f) {
                                    if (pitch == 0.7936508f) targetPitch = "Normal";
                                    if (pitch == 1.4920635f) targetPitch = "High";
                                }
                                break;
                            case "Normal":
                                if (pitch != 0.7936508f) {
                                    if (pitch == 0.0952381f) targetPitch = "Low";
                                    if (pitch == 1.4920635f) targetPitch = "High";
                                }
                                break;
                            case "High":
                                if (pitch != 1.4920635f) {
                                    if (pitch == 0.0952381f) targetPitch = "Low";
                                    if (pitch == 0.7936508f) targetPitch = "Normal";
                                }
                                break;
                            default:
                                break;
                        }
                    }
                }
            }
        }
    }
}
