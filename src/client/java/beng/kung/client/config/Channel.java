package beng.kung.client.config;

public enum Channel {
    ALL("All Chat", "ac ", 10),
    PARTY("Party", "pc ", 2),
    COOP("Co-op", "cc ", 10),
    GUILD("Guild", "gc ", 10),
    DM("DMs", "msg ", 10),
    OFFICER("Officer", "oc ", 10);

    public final String channelName;
    public final String sendCommand;
    public final int tickDelay;

    Channel(String name, String command, int tickDelay) {
        channelName = name;
        sendCommand = command;
        this.tickDelay = tickDelay;
    }
}
