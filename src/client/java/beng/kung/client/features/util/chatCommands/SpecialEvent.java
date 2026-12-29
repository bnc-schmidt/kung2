package beng.kung.client.features.util.chatCommands;

public enum SpecialEvent {
    YOTP("Year of the Pig", 12, 11, 1),
    YOTW("Year of the Witch", 12, 8, 1),
    YOTS("Year of the Seal", 12, 6, 1),

    JERRY("Mayor Jerry", 24, 17, 89),
    DERPY("Mayor Derpy", 24, 9, 89),
    SCORP("Mayor Scorpius", 24, 1, 89);

    public final String name;
    public final int moduloValue;
    public final int moduloRest;
    public final int startingDay;

    SpecialEvent(String event, int modVal, int modRest, int startDay) {
        name = event;
        moduloValue = modVal;
        moduloRest = modRest;
        startingDay = startDay;
    }
}
