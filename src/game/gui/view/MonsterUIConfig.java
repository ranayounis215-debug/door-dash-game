package game.gui.view;



public enum MonsterUIConfig {




    MIKE       ("Mike Wazowski",          "#071a09",   "#22c55e",    "mike",        "Dasher"),
    SULLY      ("James P. Sullivan",      "#0d1f3d",   "#3b82f6",    "sully",       "Dynamo"),
    RANDALL    ("Randall Boggs",          "#130a28",   "#7c3aed",    "randall",     "Schemer"),
    CELIA      ("Celia Mae",              "#1a0d1a",   "#c084fc",    "celia",       "Multitasker"),
    ROZ        ("Roz",                    "#1a0505",   "#dc2626",    "roz",         "Multitasker"),
    FUNGUS     ("Fungus",                 "#1a0a0f",   "#f472b6",    "fungus",      "Dasher"),
    WATERNOOSE ("Henry J. Waternoose",    "#050a1a",   "#1d4ed8",    "waternoose",  "Schemer"),
    YETI       ("Yeti",                   "#071520",   "#7dd3fc",    "abominable",  "Dynamo");

    public final String monsterName;
    public final String panelBgColor;
    public final String accentColor;
    public final String imageKey;

    public final String displayType;

    MonsterUIConfig(String monsterName, String panelBgColor,
                    String accentColor, String imageKey, String displayType) {
        this.monsterName  = monsterName;
        this.panelBgColor = panelBgColor;
        this.accentColor  = accentColor;
        this.imageKey     = imageKey;
        this.displayType  = displayType;
    }

    
    public static MonsterUIConfig forName(String name) {
        if (name == null) return MIKE;
        for (MonsterUIConfig cfg : values()) {
            if (cfg.monsterName.equalsIgnoreCase(name.trim())) return cfg;
        }
        System.err.println("MonsterUIConfig: unknown monster name '" + name + "' — using fallback");
        return MIKE;
    }

    
    public String portraitPath() {
        return "/images/" + imageKey + ".png";
    }

    
    public String effectPath(String effect) {
        return "/status_effects/" + imageKey + "_" + effect + ".png";
    }

    
    public double popupDurationSeconds(int turns) {
        return Math.min(2.5 + Math.max(0, turns) * 0.5, 4.5);
    }
}

