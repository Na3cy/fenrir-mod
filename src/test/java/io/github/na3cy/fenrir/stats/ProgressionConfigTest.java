package io.github.na3cy.fenrir.stats;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/** Checks configuration parsing without starting a game. */
public final class ProgressionConfigTest {
    private ProgressionConfigTest() {}

    public static void main(String[] args) throws IOException {
        Properties defaults = new Properties();
        try (InputStream input = ProgressionConfigTest.class.getResourceAsStream("/fenrir-defaults.properties")) {
            if (input == null) {
                throw new AssertionError("Missing packaged defaults");
            }
            defaults.load(input);
        }
        ProgressionConfig config = ProgressionConfig.parse(defaults);
        check(config.xpPerLevel() == 100 && config.pointsPerLevel() == 3 && config.xpPerHostileKill() == 10,
                "default leveling settings");
        check(config.bonuses().size() == Stat.values().length && config.bonuses().get(Stat.VITALITY) == 1.0,
                "default stat bonuses");

        for (String key : new String[]{"xp_per_level", "points_per_level", "xp_per_hostile_kill"}) {
            for (String invalid : new String[]{"bad", "", "2147483648", "0", "1000001", null}) {
                expectInvalid(defaults, key, invalid);
            }
        }
        for (Stat stat : Stat.values()) {
            String key = "bonus." + stat.name().toLowerCase(Locale.ROOT);
            for (String invalid : new String[]{"bad", "", "NaN", "Infinity", "-0.1", "101", null}) {
                expectInvalid(defaults, key, invalid);
            }
        }

        Properties limits = new Properties();
        limits.putAll(defaults);
        limits.setProperty("xp_per_level", "1");
        limits.setProperty("points_per_level", "1000000");
        limits.setProperty("xp_per_hostile_kill", "1000000");
        limits.setProperty("bonus.might", "0");
        limits.setProperty("bonus.vitality", "100");
        config = ProgressionConfig.parse(limits);
        check(config.xpPerLevel() == 1 && config.pointsPerLevel() == 1_000_000
                && config.xpPerHostileKill() == 1_000_000, "integer limits remain valid");
        check(config.bonuses().get(Stat.MIGHT) == 0.0 && config.bonuses().get(Stat.VITALITY) == 100.0,
                "bonus limits remain valid");
        System.out.println("Progression configuration checks passed");
    }

    private static void expectInvalid(Properties defaults, String key, String value) {
        Properties properties = new Properties();
        properties.putAll(defaults);
        if (value == null) {
            properties.remove(key);
        } else {
            properties.setProperty(key, value);
        }
        try {
            ProgressionConfig.parse(properties);
            throw new AssertionError("Invalid setting accepted: " + key + " = " + value);
        } catch (IllegalArgumentException error) {
            check(("Invalid Fenrir setting: " + key).equals(error.getMessage()),
                    "Invalid setting must identify its key: " + key + " = " + value);
        }
    }

    private static void check(boolean result, String description) {
        if (!result) {
            throw new AssertionError(description);
        }
    }
}
