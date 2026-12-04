package beng.kung.client.config;

public enum Channel {
    ALL("All Chat", "ac ", 20),
    PARTY("Party", "pc ", 1),
    COOP("Co-op", "cc ", 20),
    GUILD("Guild", "gc ", 20),
    DM("DMs", "msg ", 20),
    OFFICER("Officer", "oc ", 20);

    public final String channelName;
    public final String sendCommand;
    public final int tickDelay;

    Channel(String name, String command, int tickDelay) {
        channelName = name;
        sendCommand = command;
        this.tickDelay = tickDelay;
    }
}
