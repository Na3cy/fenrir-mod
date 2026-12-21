package io.github.na3cy.fenrir.stats;

/** Immutable progression. Only the server may replace a player's state. */
public record Progression(int level, int xp, int points, int might, int agility,
                          int perception, int intellect, int vitality) {
    public static final Progression START = new Progression(1, 0, 0, 0, 0, 0, 0, 0);

    public Progression {
        if (level < 1 || xp < 0 || points < 0 || might < 0 || agility < 0
                || perception < 0 || intellect < 0 || vitality < 0) {
            throw new IllegalArgumentException("Progression values must be non-negative and level must be positive");
        }
    }

    public Progression gainXp(int amount, int xpPerLevel, int pointsPerLevel) {
        if (amount < 0 || xpPerLevel < 1 || pointsPerLevel < 1) {
            throw new IllegalArgumentException("Invalid XP or leveling settings");
        }
        long total = (long) xp + amount;
        long levels = total / xpPerLevel;
        return new Progression(Math.toIntExact(level + levels), (int) (total % xpPerLevel),
                Math.toIntExact(points + levels * pointsPerLevel), might, agility, perception, intellect, vitality);
    }

    public Progression allocate(Stat stat) {
        if (points == 0) {
            throw new IllegalStateException("No unspent stat points");
        }
        return switch (stat) {
            case MIGHT -> new Progression(level, xp, points - 1, Math.incrementExact(might), agility, perception, intellect, vitality);
            case AGILITY -> new Progression(level, xp, points - 1, might, Math.incrementExact(agility), perception, intellect, vitality);
            case PERCEPTION -> new Progression(level, xp, points - 1, might, agility, Math.incrementExact(perception), intellect, vitality);
            case INTELLECT -> new Progression(level, xp, points - 1, might, agility, perception, Math.incrementExact(intellect), vitality);
            case VITALITY -> new Progression(level, xp, points - 1, might, agility, perception, intellect, Math.incrementExact(vitality));
        };
    }

    public int value(Stat stat) {
        return switch (stat) {
            case MIGHT -> might;
            case AGILITY -> agility;
            case PERCEPTION -> perception;
            case INTELLECT -> intellect;
            case VITALITY -> vitality;
        };
    }
}
