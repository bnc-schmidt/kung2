package beng.kung;

public enum Island {
    HUB ("hub", "Hub", "hub"),
    PRIVATE ("dynamic", "Private Island", "is", "island", "private", "priv"),
    GARDEN ("garden", "Garden", "garden"),
    FARMING ("farming_1", "The Farming Islands", "barn", "desert"),
    PARK ("foraging_1", "The Park", "park", "foraging"),
    GALATEA ("foraging_2", "Moonglade Marsh", "galatea"),
    GOLD_MINE ("mining_1", "Gold Mine", "gold"),
    DEEP_CAVERNS ("mining_2", "Deep Caverns", "deep", "cavern", "caverns"),
    DWARVEN_MINES ("mining_3", "Dwarven Mines", "dwarven", "dwarves", "mines", "dm"),
    CRYSTAL_HOLLOWS ("crystal_hollows", "Crystal Hollows", "crystal", "hollows", "ch"),
    SPIDERS_DEN ("combat_1", "Spider's Den", "spider", "den"),
    END ("combat_3", "The End", "end"),
    CRIMSON_ISLE ("crimson_isle", "Crimson Isle", "crimson", "isle", "ci"),
    BACKWATER_BAYOU ("fishing_1", "Backwater Bayou", "bayou", "backwater"),
    LOTUS_ATOLL ("lotus_atoll", "Lotus Atoll", "lotus", "atoll"),
    JERRYS_WORKSHOP ("winter", "Jerry's Workshop", "jerry", "winter"),
    DUNGEON_HUB ("dungeon_hub", "Dungeon Hub", "dh"),
    CATACOMBS ("dungeon", "The Catacombs", "dung", "catacombs", "cata"),
    KUUDRA ("kuudra", "Kuudra", "kuudra"),
    RIFT ("rift", "The Rift", "rift"),
    GLACITE_MINESHAFTS ("mineshaft", "Mineshaft", "mineshaft", "shaft");

    private final String internalName;
    private final String officialName;
    private final String[] aliases;

    Island(String internalName, String officialName, String... aliases) {
        this.internalName = internalName;
        this.officialName = officialName;
        this.aliases = new String[aliases.length];
        System.arraycopy(aliases, 0, this.aliases, 0, aliases.length);
    }
}
