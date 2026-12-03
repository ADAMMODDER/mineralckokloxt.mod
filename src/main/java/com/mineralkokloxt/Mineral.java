package com.mineralkokloxt;

/**
 * The 20 minerals. Stats are tunable here:
 * durability (tool durability), miningLevel (2=iron, 3=diamond, 4=netherite tier),
 * miningSpeed, attackDamage, enchantability.
 */
public enum Mineral {
    AURELITE("aurelite", 900, 2, 6.5F, 2.5F, 15),
    VORLIUM("vorlium", 1200, 2, 7.0F, 3.0F, 14),
    CRYSTAR("crystar", 1500, 3, 8.0F, 3.5F, 20),
    TENBRITE("tenbrite", 800, 2, 6.0F, 2.0F, 12),
    SOLARITE("solarite", 2000, 3, 9.0F, 4.0F, 22),
    NYXITE("nyxite", 2400, 4, 9.5F, 4.5F, 25),
    FERROVANE("ferrovane", 1000, 2, 7.5F, 3.0F, 14),
    DRAKIUM("drakium", 2700, 4, 10.0F, 5.0F, 28),
    LUMINEX("luminex", 1300, 3, 8.5F, 3.5F, 18),
    VERDALITE("verdalite", 1100, 2, 7.0F, 3.0F, 16),
    OBSIDRINE("obsidrine", 2600, 4, 9.5F, 4.5F, 26),
    PYRINTH("pyrinth", 1700, 3, 8.5F, 4.0F, 21),
    MYTHRANE("mythrane", 2200, 4, 9.0F, 4.5F, 24),
    QUARTZYN("quartzyn", 1000, 2, 7.0F, 2.5F, 13),
    HEMAXITE("hemaxite", 1450, 3, 8.0F, 3.5F, 19),
    FROSTAL("frostal", 1350, 3, 8.0F, 3.0F, 17),
    UMBRITE("umbrite", 2100, 4, 9.0F, 4.0F, 23),
    ZEPHYRITE("zephyrite", 1600, 3, 8.5F, 3.5F, 20),
    ARGENTRIX("argentrix", 1250, 3, 8.0F, 3.0F, 16),
    KOKLOXITE("kokloxite", 3000, 4, 10.5F, 5.5F, 30);

    public final String id;
    public final int durability;
    public final int miningLevel;
    public final float miningSpeed;
    public final float attackDamage;
    public final int enchantability;

    Mineral(String id, int durability, int miningLevel, float miningSpeed, float attackDamage, int enchantability) {
        this.id = id;
        this.durability = durability;
        this.miningLevel = miningLevel;
        this.miningSpeed = miningSpeed;
        this.attackDamage = attackDamage;
        this.enchantability = enchantability;
    }

    public String displayName() {
        return Character.toUpperCase(id.charAt(0)) + id.substring(1);
    }

    /** Explosion power for the explosive ball: scales with durability, capped at 8. */
    public float explosionPower() {
        return Math.min(8.0F, 1.5F + durability / 500.0F);
    }

    public static Mineral byId(String id) {
        for (Mineral m : values()) {
            if (m.id.equals(id)) return m;
        }
        return null;
    }
}
