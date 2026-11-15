package com.acuteterror233.mite.world.entity.ai.sickness;

import net.minecraft.world.level.Level;

/**
 * Single time source for the animal sickness system.
 *
 * <p>Every timer (check cadence, thirst and grazing quench windows, and the untreated-sickness
 * death deadline) is stamped with {@code LevelData#getGameTime()} instead of the overworld
 * clock. The clock is what {@code /time set}, {@code /time add}, {@code /time pause} and
 * {@code /time rate} rewrite, so a single {@code /time set day} would otherwise push every
 * stored deadline into the past and kill whole herds at once, while a paused or slowed clock
 * would freeze or stretch the sickness timers. Game time only advances with real ticks, never
 * jumps, and is shared by every dimension through the primary level data.</p>
 */
public final class SicknessClock {
    private SicknessClock() {
    }

    /**
     * @param level any level of the running server
     * @return the monotonically increasing game time in ticks
     */
    public static long now(Level level) {
        return level.getLevelData().getGameTime();
    }
}
