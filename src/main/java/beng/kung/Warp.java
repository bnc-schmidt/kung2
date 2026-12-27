package beng.kung;

public enum Warp {
    ISLAND("island", "is"),
    GARDEN("garden"),
    HUB("hub"),
    CASTLE("castle"),
    MUSEUM("museum"),
    WIZARD("wizard"),
    DARK_AUCTION("da"),
    CRYPTS("crypts"),
    ELIZABETH("elizabeth"),
    STONKS("stonks"),
    TAYLOR("taylor"),
    CARNIVAL("carnival"),
    DUNGEON_HUB("dungeon_hub", "dh"),
    BARN("barn"),
    DESERT("desert"),
    TRAPPERS_DEN("trapper", "pelt"),
    GLOWING("glowing"),
    PARK("park"),
    JUNGLE("jungle"),
    HOWLING_CAVE("howling_cave"),
    GALATEA("galatea"),
    MURKWATER_LOCH("murkwater", "murk", "loch"),
    TORRHUS_CANYON("torrhus", "canyon"),
    SPRINGS("springs"),
    CRITTER_SAFARI("critter_safari", "safari"),
    GOLD("gold"),
    DEEP("deep", "caverns"),
    DWARVES("dwarves", "dwarven", "mines"),
    FORGE("forge"),
    BASECAMP("basecamp", "base", "camp"),
    CRYSTAL_HOLLOWS("crystals", "ch"),
    CRYSTAL_NUCLEUS("nucleus", "cn", "nuc"),
    SPIDERS_DEN("spiders"),
    TOP_OF_NEST("nest", "top"),
    ARACHNES_SANCTUARY("sanctuary", "arachne"),
    END("end"),
    DRAGONS("dragons"),
    SEPULTURE("sepulture", "void"),
    CRIMSON_ISLE("crimson", "isle", "ci"),
    SMOLDERING_TOMB("smoldering_tomb", "smold"),
    FORGOTTEN_SKULL("kuudra"),
    WASTELAND("wasteland"),
    SCARELTON("scarleton"),
    DRAGONTAIL("dragontail"),
    BACKWATER_BAYOU("backwater", "bayou"),
    LOTUS_ATOLL("lotus"),
    RIFT("rift"),
    JERRYS_WORKSHOP("jerry", "winter"),
    RESTLESS_CAVE("restless");

    private String[] aliases;

    Warp(String... aliases) {
        if (aliases.length > 0) {
            this.aliases = new String[aliases.length];
            System.arraycopy(aliases, 0, this.aliases, 0, aliases.length);
        }
    }

    public String[] getAliases() {
        return this.aliases;
    }
}
