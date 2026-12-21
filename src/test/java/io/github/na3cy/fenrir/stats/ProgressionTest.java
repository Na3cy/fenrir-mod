package io.github.na3cy.fenrir.stats;

/** Dependency-free checks, run by Gradle's check task. */
public final class ProgressionTest {
    private ProgressionTest() {}

    public static void main(String[] args) {
        Progression start = Progression.START;
        check(start.level() == 1 && start.points() == 0, "initial state");
        Progression partial = start.gainXp(99, 100, 3);
        check(partial.level() == 1 && partial.xp() == 99, "partial XP");
        Progression leveled = partial.gainXp(201, 100, 3);
        check(leveled.level() == 4 && leveled.points() == 9 && leveled.xp() == 0, "multiple level-ups");
        Progression spent = leveled;
        for (Stat stat : Stat.values()) {
            spent = spent.allocate(stat);
            check(spent.value(stat) == 1, "allocation: " + stat);
        }
        check(spent.points() == 4 && leveled.points() == 9, "spending is immutable");
        Progression largeAward = start.gainXp(1_000_000, 1, 1_000_000);
        check(largeAward.level() == 1_000_001 && largeAward.xp() == 0
                && largeAward.points() == Integer.MAX_VALUE, "permitted settings cannot overflow points");
        Progression nearPointLimit = new Progression(2, 99, Integer.MAX_VALUE - 1, 1, 2, 3, 4, 5);
        Progression fullPoints = nearPointLimit.gainXp(1, 100, 3);
        check(fullPoints.equals(new Progression(3, 0, Integer.MAX_VALUE, 1, 2, 3, 4, 5)),
                "point limit preserves level and allocated stats");
        Progression nearLevelLimit = new Progression(Integer.MAX_VALUE - 1, 9, 5, 1, 2, 3, 4, 5);
        Progression fullLevel = nearLevelLimit.gainXp(1_000_000, 10, 3);
        check(fullLevel.equals(new Progression(Integer.MAX_VALUE, 0, 8, 1, 2, 3, 4, 5)),
                "level limit awards points only for levels actually gained");
        check(fullLevel.gainXp(1_000_000, 1, 1_000_000).equals(fullLevel),
                "XP at the level limit cannot award more points");
        Progression largeTotal = new Progression(1, Integer.MAX_VALUE, 0, 0, 0, 0, 0, 0)
                .gainXp(1_000_000, 1_000_000, 1);
        check(largeTotal.level() == 2149 && largeTotal.xp() == 483647 && largeTotal.points() == 2148,
                "saved XP plus award uses wide arithmetic");
        expectIllegalState(() -> start.allocate(Stat.MIGHT));
        try {
            start.gainXp(-1, 100, 3);
            throw new AssertionError("negative XP accepted");
        } catch (IllegalArgumentException expected) {
            // Negative awards must be rejected.
        }
        System.out.println("Progression checks passed");
    }

    private static void expectIllegalState(Runnable action) {
        try {
            action.run();
            throw new AssertionError("unfunded allocation accepted");
        } catch (IllegalStateException expected) {
            // An unearned point cannot be spent.
        }
    }

    private static void check(boolean result, String description) {
        if (!result) {
            throw new AssertionError(description);
        }
    }
}
