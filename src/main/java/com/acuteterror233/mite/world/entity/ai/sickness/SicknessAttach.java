package com.acuteterror233.mite.world.entity.ai.sickness;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Locale;

/**
 * Small shared surface for the per-species sickness mixins: the enable gate, save/load
 * plumbing (which hides the clock and rules lookups) and the player-facing status line.
 * The mixins themselves stay thin because {@code Mob#goalSelector} is protected and can only
 * be reached from a subclass.
 */
public final class SicknessAttach {
    /** Ticks in one in-game day, used to render the death countdown. */
    private static final long TICKS_PER_DAY = 24000L;

    private SicknessAttach() {
    }

    /**
     * Applies the configuration gate for one animal: an id that is absent from
     * {@code animals} means the species is switched off, in which case any state inherited
     * from an older save is cleared so the animal keeps its drops and production.
     *
     * @param animal the animal being constructed
     * @param state  its sickness state
     * @return whether the sickness goals should be registered
     */
    public static boolean isEnabledFor(Animal animal, SicknessState state) {
        if (isEnabled(animal)) {
            return true;
        }
        state.reset();
        return false;
    }

    /** @return whether the animal's species is switched on in the configuration. */
    public static boolean isEnabled(Animal animal) {
        return SicknessRules.get().isEnabled(BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()));
    }

    /** Persists the state, stamping the current save version. */
    public static void save(SicknessState state, ValueOutput output) {
        state.save(output);
    }

    /**
     * Restores and, for version 1 data, migrates the state against the current game time.
     *
     * <p>Save data is restored <em>after</em> the constructor ran, so a species that the player
     * switched off must be gated again here: otherwise an animal that was sick when the species
     * was disabled would come back permanently sick, with no check goal left to clear it.</p>
     */
    public static void load(Animal animal, SicknessState state, ValueInput input) {
        if (!isEnabled(animal)) {
            state.reset();
            return;
        }
        state.load(input, SicknessClock.now(animal.level()), SicknessRules.get());
    }

    /** @return whether the animal is sick, so the caller should skip its death loot. */
    public static boolean suppressesLoot(Animal animal) {
        return animal instanceof SicknessCap cap && cap.mme$sicknessState().sick;
    }

    /**
     * Builds the shift-right-click status line: overall state plus the four need readings.
     *
     * @param animal the inspected animal
     * @param state  its sickness state
     * @param rules  shared configuration
     * @return a single grey line suitable for the action bar
     */
    public static Component describe(Animal animal, SicknessState state, SicknessRules rules) {
        long now = SicknessClock.now(animal.level());
        Component head;
        if (state.sick) {
            float days = state.deathAt > now
                    ? (state.deathAt - now) / (float) TICKS_PER_DAY
                    : 0.0F;
            head = Component.translatable("mme.sickness.status.sick",
                    String.format(Locale.ROOT, "%.1f", days));
        } else {
            head = Component.translatable("mme.sickness.status.healthy");
        }
        Component needs = Component.translatable("mme.sickness.status.needs",
                reading(state, SicknessType.LIGHT, rules),
                reading(state, SicknessType.WATER, rules),
                reading(state, SicknessType.CROWD, rules),
                rules.grassKind(BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType())) == SicknessRules.GrassKind.NONE
                        ? "—"
                        : reading(state, SicknessType.GRASS, rules));
        return Component.empty().append(head).append("  ").append(needs).withStyle(ChatFormatting.GRAY);
    }

    /** @return {@code progress/threshold} for one need. */
    private static String reading(SicknessState state, SicknessType type, SicknessRules rules) {
        return state.progress[type.ordinal()] + "/" + rules.sickThreshold;
    }
}
