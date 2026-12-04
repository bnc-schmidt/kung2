package beng.kung.client.config;

public enum Channel {
    ALL("All Chat", "ac "),
    PARTY("Party", "pc "),
    COOP("Co-op", "cc "),
    GUILD("Guild", "gc "),
    DM("DMs", "msg "),
    OFFICER("Officer", "oc ");

    public final String channelName;
    public final String sendCommand;

    Channel(String name, String command) {
        channelName = name;
        sendCommand = command;
    }
}
