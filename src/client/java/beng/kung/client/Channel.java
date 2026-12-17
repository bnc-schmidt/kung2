package beng.kung.client;

import beng.kung.client.ui.Theme;

public enum Channel {
    ALL("All Chat", "ac ", 100, Theme.COLOR_ALL),
    PARTY("Party", "pc ", 2, Theme.COLOR_PARTY),
    COOP("Co-op", "cc ", 10, Theme.COLOR_COOP),
    GUILD("Guild", "gc ", 10, Theme.COLOR_GUILD),
    DM("DMs", "msg ", 10, Theme.COLOR_DM),
    OFFICER("Officer", "oc ", 10, Theme.COLOR_OFFICER);

    public final String channelName;
    public final String sendCommand;
    public final int tickDelay;
    public final int color;

    Channel(String name, String command, int tickDelay, int col) {
        channelName = name;
        sendCommand = command;
        this.tickDelay = tickDelay;
        color = col;
    }

    public static Channel getChannelFromName(String name) {
        for (Channel c : values()) {
            if (c.channelName.equals(name)) {
                return c;
            }
        }
        return null;
    }
}
