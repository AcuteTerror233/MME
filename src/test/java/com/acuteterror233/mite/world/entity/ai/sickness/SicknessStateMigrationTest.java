package com.acuteterror233.mite.world.entity.ai.sickness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit tests for the version 1 → 2 save migration of {@link SicknessState}.
 *
 * <p>Version 1 stamped the thirst/grazing quench windows and the death deadline with the
 * overworld clock, which {@code /time set|add|rate|pause} can move arbitrarily. The migration
 * therefore only clamps values that cannot be legitimate, and must leave a genuinely expired
 * deadline alone so an animal that was away in an unloaded chunk still dies on its next check.
 * Only the pure numeric core is exercised here; the {@code ValueInput}/{@code ValueOutput}
 * round trip needs a running game and is covered by the GameTest suite.</p>
 */
class SicknessStateMigrationTest {
    /** Configured thirst quench window used by the fixtures. */
    private static final long THIRST_QUENCH = 12000L;
    /** Configured grazing quench window used by the fixtures. */
    private static final long GRAZE_QUENCH = 12000L;
    /** Configured minimum death delay used by the fixtures. */
    private static final long DEATH_MIN = 24000L;
    /** Configured maximum death delay used by the fixtures. */
    private static final long DEATH_MAX = 36000L;

    /** Runs the migration with the fixture configuration. */
    private static void migrate(SicknessState state, long now) {
        state.migrateFromOverworldClock(now, THIRST_QUENCH, GRAZE_QUENCH, DEATH_MIN, DEATH_MAX);
    }

    @Test
    void plausibleValuesAreLeftAlone() {
        SicknessState state = new SicknessState();
        state.sick = true;
        state.waterUntil = 5000L + 4000L;
        state.grazeUntil = 5000L + 3000L;
        state.deathAt = 5000L + 30000L;

        migrate(state, 5000L);

        assertEquals(9000L, state.waterUntil, "in-window thirst timer");
        assertEquals(8000L, state.grazeUntil, "in-window grazing timer");
        assertEquals(35000L, state.deathAt, "in-window death deadline");
    }

    @Test
    void clockJumpIntoTheFutureResetsQuenchWindows() {
        SicknessState state = new SicknessState();
        state.waterUntil = 1000L + 50000L;
        state.grazeUntil = 1000L + 50000L;

        migrate(state, 1000L);

        assertEquals(0L, state.waterUntil, "quench timer beyond its own window is impossible");
        assertEquals(0L, state.grazeUntil, "quench timer beyond its own window is impossible");
    }

    @Test
    void absurdDeathDeadlineIsRescheduledInsteadOfKilling() {
        SicknessState state = new SicknessState();
        state.sick = true;
        state.deathAt = 1000L + 900000L;

        migrate(state, 1000L);

        assertEquals(1000L + DEATH_MIN, state.deathAt, "re-rolled at the minimum delay");
    }

    @Test
    void expiredDeadlineIsKeptSoTheAnimalStillDies() {
        SicknessState state = new SicknessState();
        state.sick = true;
        state.deathAt = 500L - 120000L;

        migrate(state, 500L);

        assertEquals(500L - 120000L, state.deathAt, "a genuinely expired deadline must survive");
    }

    @Test
    void healthyAnimalWithFutureDeadlineLosesIt() {
        SicknessState state = new SicknessState();
        state.sick = false;
        state.deathAt = 1000L + 900000L;

        migrate(state, 1000L);

        assertEquals(0L, state.deathAt, "a healthy animal has no death sentence");
    }

    @Test
    void resetClearsEveryField() {
        SicknessState state = new SicknessState();
        state.progress[SicknessType.WATER.ordinal()] = 600;
        state.sick = true;
        state.deathAt = 42L;
        state.waterUntil = 43L;
        state.grazeUntil = 44L;

        state.reset();

        for (int value : state.progress) {
            assertEquals(0, value, "progress cleared");
        }
        assertFalse(state.sick, "sickness cleared");
        assertEquals(0L, state.deathAt, "death deadline cleared");
        assertEquals(0L, state.waterUntil, "thirst timer cleared");
        assertEquals(0L, state.grazeUntil, "grazing timer cleared");
    }

    @Test
    void sicknessProgressArrayCoversEveryNeed() {
        SicknessState state = new SicknessState();
        assertEquals(SicknessType.COUNT, state.progress.length, "one slot per need");
        assertTrue(SicknessType.COUNT >= 4, "light, water, crowd and grass are tracked");
    }
}
