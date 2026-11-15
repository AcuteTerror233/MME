package com.acuteterror233.mite.world.entity.ai.sickness;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Mutable per-animal sickness bookkeeping: one progress value per need, the quench timers
 * for thirst and grazing, the current sickness flag, and the untreated-sickness death
 * deadline.
 *
 * <p>Save format: version 2 stores the progress values keyed by {@link SicknessType} name
 * plus a {@code mme:SicknessTimeBase} marker. Version 1 (int array indexed by enum ordinal,
 * overworld-clock timestamps) is still read and migrated once on load. Timestamps are
 * {@link SicknessClock} game time, so they survive {@code /time} commands and clock
 * pause/rate changes.</p>
 */
public class SicknessState {
    /** Current save format; anything below this is migrated on load. */
    private static final int SAVE_VERSION = 2;
    /** Save key holding the format version. */
    private static final String KEY_VERSION = "mme:SicknessTimeBase";
    /** Save key holding the per-need progress values. */
    private static final String KEY_PROGRESS = "mme:SicknessProgress";

    /** Name-keyed progress so adding or reordering {@link SicknessType} never shifts old saves. */
    private static final Codec<Map<String, Integer>> PROGRESS_CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT);

    /** Progress toward sickness per need; 0 means the need is fully satisfied. */
    public final int[] progress = new int[SicknessType.COUNT];
    /** Whether the animal currently counts as sick. */
    public boolean sick;
    /** Clock time at which an untreated sick animal dies of the sickness; 0 when healthy. */
    public long deathAt;
    /** Clock time until which the animal's thirst stays quenched after drinking. */
    public long waterUntil;
    /** Clock time until which the animal's grazing need stays satisfied after eating. */
    public long grazeUntil;

    /** Persists the state into the animal's save data. */
    public void save(ValueOutput output) {
        output.putInt(KEY_VERSION, SAVE_VERSION);
        Map<String, Integer> named = new HashMap<>(SicknessType.COUNT * 2);
        for (SicknessType type : SicknessType.values()) {
            named.put(type.name(), progress[type.ordinal()]);
        }
        output.store(KEY_PROGRESS, PROGRESS_CODEC, named);
        output.putBoolean("mme:Sick", sick);
        output.putLong("mme:SicknessDeathAt", deathAt);
        output.putLong("mme:WaterUntil", waterUntil);
        output.putLong("mme:GrazeUntil", grazeUntil);
    }

    /**
     * Restores the state from the animal's save data and migrates version 1 recordings.
     *
     * @param input the animal's save data
     * @param now   current game time, see {@link SicknessClock#now}
     * @param rules shared configuration, used by the migration clamps
     */
    public void load(ValueInput input, long now, SicknessRules rules) {
        int version = input.getIntOr(KEY_VERSION, 1);
        Arrays.fill(progress, 0);
        Optional<Map<String, Integer>> named = readNamedProgress(input);
        if (named.isPresent()) {
            named.get().forEach((name, value) -> {
                try {
                    progress[SicknessType.valueOf(name).ordinal()] = Math.max(0, value);
                } catch (IllegalArgumentException ignored) {
                    // A need type that no longer exists: drop it rather than fail the load.
                }
            });
        } else {
            input.getIntArray(KEY_PROGRESS).ifPresent(values -> {
                int length = Math.min(values.length, progress.length);
                for (int i = 0; i < length; i++) {
                    progress[i] = Math.max(0, values[i]);
                }
            });
        }
        sick = input.getBooleanOr("mme:Sick", false);
        deathAt = input.getLongOr("mme:SicknessDeathAt", 0L);
        waterUntil = input.getLongOr("mme:WaterUntil", 0L);
        grazeUntil = input.getLongOr("mme:GrazeUntil", 0L);
        if (version < SAVE_VERSION) {
            migrateFromOverworldClock(now, rules.thirstQuenchTicks, rules.grazeQuenchTicks,
                    rules.deathDelayMinTicks, rules.deathDelayMaxTicks);
        }
    }

    /** @return the name-keyed progress map, or empty when the data is still in the legacy array form. */
    private static Optional<Map<String, Integer>> readNamedProgress(ValueInput input) {
        try {
            return input.read(KEY_PROGRESS, PROGRESS_CODEC);
        } catch (RuntimeException ignored) {
            // A version 1 int array under the same key: fall through to the legacy reader.
            return Optional.empty();
        }
    }

    /**
     * Version 1 migration: timestamps were stamped with the overworld clock, which
     * {@code /time set|add|rate|pause} can move. Only values that cannot be legitimate are
     * clamped, so a deadline that genuinely expired while the chunk was unloaded still kills
     * the animal on the next check.
     *
     * <p>Kept free of {@link SicknessRules} so JUnit can drive it without binding registries.</p>
     *
     * @param now           current game time
     * @param thirstQuench  configured thirst quench window in ticks
     * @param grazeQuench   configured grazing quench window in ticks
     * @param deathDelayMin configured minimum death delay in ticks
     * @param deathDelayMax configured maximum death delay in ticks
     */
    void migrateFromOverworldClock(long now, long thirstQuench, long grazeQuench, long deathDelayMin, long deathDelayMax) {
        if (waterUntil - now > thirstQuench) {
            waterUntil = 0L;
        }
        if (grazeUntil - now > grazeQuench) {
            grazeUntil = 0L;
        }
        if (deathAt - now > deathDelayMax * 2L) {
            deathAt = sick ? now + deathDelayMin : 0L;
        }
    }

    /** Clears every value; used when a species is switched off in the configuration. */
    public void reset() {
        Arrays.fill(progress, 0);
        sick = false;
        deathAt = 0L;
        waterUntil = 0L;
        grazeUntil = 0L;
    }
}
