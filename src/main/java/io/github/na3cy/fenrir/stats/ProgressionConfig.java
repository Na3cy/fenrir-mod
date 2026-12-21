package io.github.na3cy.fenrir.stats;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

record ProgressionConfig(int xpPerLevel, int pointsPerLevel, int xpPerHostileKill, Map<Stat, Double> bonuses) {
    static ProgressionConfig load() {
        Properties properties = new Properties();
        Path override = FabricLoader.getInstance().getConfigDir().resolve("fenrir.properties");
        try (InputStream defaults = ProgressionConfig.class.getResourceAsStream("/fenrir-defaults.properties")) {
            if (defaults == null) {
                throw new IllegalStateException("Missing packaged Fenrir progression defaults");
            }
            properties.load(defaults);
            if (Files.exists(override)) {
                try (InputStream input = Files.newInputStream(override)) {
                    properties.load(input);
                }
            }
        } catch (IOException error) {
            throw new IllegalStateException("Could not read Fenrir progression configuration", error);
        }
        return parse(properties);
    }

    static ProgressionConfig parse(Properties properties) {
        Map<Stat, Double> bonuses = new EnumMap<>(Stat.class);
        for (Stat stat : Stat.values()) {
            String key = "bonus." + stat.name().toLowerCase(Locale.ROOT);
            double bonus;
            try {
                bonus = Double.parseDouble(properties.getProperty(key, ""));
            } catch (NumberFormatException error) {
                throw new IllegalArgumentException("Invalid Fenrir setting: " + key, error);
            }
            if (!Double.isFinite(bonus) || bonus < 0 || bonus > 100) {
                throw new IllegalArgumentException("Invalid Fenrir setting: " + key);
            }
            bonuses.put(stat, bonus);
        }
        return new ProgressionConfig(positive(properties, "xp_per_level"), positive(properties, "points_per_level"),
                positive(properties, "xp_per_hostile_kill"), Map.copyOf(bonuses));
    }

    private static int positive(Properties properties, String key) {
        int value;
        try {
            value = Integer.parseInt(properties.getProperty(key, ""));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Invalid Fenrir setting: " + key, error);
        }
        if (value < 1 || value > 1_000_000) {
            throw new IllegalArgumentException("Invalid Fenrir setting: " + key);
        }
        return value;
    }
}
