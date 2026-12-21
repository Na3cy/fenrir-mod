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
