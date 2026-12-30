package cz.phantom.minigames.core;

/** 20 miniher. Vyřazení se losuje rovnoměrně, aréna ho jen předvádí. */
public enum GameType {
    RED_LIGHT("Červená, zelená", "Kdo se pohne na červenou, vypadává", Style.RACE),
    CHAIRS("Židličková", "Židlí je méně než hráčů", Style.SPOTS),
    ELEVATORS("Výtahy", "Některé výtahy spadnou", Style.ZONES),
    FLOOR_LAVA("Podlaha je láva", "Lávu přežijí jen ostrovy", Style.SPOTS),
    BOAT_RACE("Závod lodí", "Poslední lodě se potopí", Style.RACE),
    KING_HILL("Král kopce", "Kdo spadne z kopce, končí", Style.RING),
    GLASS_BRIDGE("Skleněný most", "Špatné sklo praskne", Style.LANES),
    TNT_RUN("TNT útěk", "Výbuchy bourají podlahu", Style.BLASTS),
    COLOR_FLOOR("Barevná podlaha", "Přežije jen správná barva", Style.ZONES),
    DOORS("Tajemné dveře", "Za některými je past", Style.ZONES),
    METEORS("Meteority", "Uhni padajícím meteoritům", Style.BLASTS),
    RISING_WATER("Stoupající voda", "Pomalí se utopí", Style.FLOOD),
    SHRINK_ZONE("Zmenšující se zóna", "Venku ze zóny se nepřežije", Style.RING),
    SPLEEF("Spleef", "Podlaha mizí pod nohama", Style.BLASTS),
    PARKOUR("Parkour sprint", "Nejpomalejší vypadávají", Style.RACE),
    PIGS("Závod na prasatech", "Poslední jezdci končí", Style.RACE),
    ANVILS("Padající kovadliny", "Stín varuje před dopadem", Style.BLASTS),
    PLATFORMS("Plošinky", "Část plošinek zmizí", Style.SPOTS),
    PVP_ARENA("PvP aréna", "Souboje s náhodným výsledkem", Style.DUELS),
    LASERS("Laserová zeď", "Laser projede řadami", Style.LANES);

    public enum Style { RACE, SPOTS, ZONES, RING, LANES, BLASTS, FLOOD, DUELS }

    public final String title, rule;
    public final Style style;

    GameType(String title, String rule, Style style) {
        this.title = title;
        this.rule = rule;
        this.style = style;
    }
}
