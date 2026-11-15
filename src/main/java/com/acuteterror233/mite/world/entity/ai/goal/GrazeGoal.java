package com.acuteterror233.mite.world.entity.ai.goal;

import com.acuteterror233.mite.world.entity.ai.sickness.SicknessCap;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessClock;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessRules;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessState;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessType;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Move-to-block goal that walks a hungry large animal to the nearest edible grass and
 * eats it: grass blocks are turned into dirt (sheep, pig), short/tall grass plants are
 * removed (cow, mooshroom, including the other half of a tall plant). The goal only starts
 * once the grazing progress reaches {@code rules.goalTriggerThreshold} and the quench window
 * from the previous meal has expired.
 */
public class GrazeGoal extends MoveToBlockGoal {
    private final Animal animal;
    private final SicknessRules rules;
    private final SicknessRules.GrassKind kind;
    private boolean eaten;

    /**
     * @param animal the hungry animal
     * @param rules  shared sickness configuration
     * @param kind   which blocks this animal eats
     */
    public GrazeGoal(Animal animal, SicknessRules rules, SicknessRules.GrassKind kind) {
        super(animal, rules.needGoalSpeed, rules.grassSearchRange, 4);
        this.animal = animal;
        this.rules = rules;
        this.kind = kind;
    }

    @Override
    public boolean canUse() {
        this.eaten = false;
        SicknessState state = ((SicknessCap) animal).mme$sicknessState();
        long now = SicknessClock.now(animal.level());
        int hunger = state.progress[SicknessType.GRASS.ordinal()];
        if (now < state.grazeUntil || hunger < rules.goalTriggerThreshold) {
            return false;
        }
        // Thirst and hunger share priority 3 and both drive movement, so only the more urgent need
        // may run. Ties alternate per check window with the drink goal, so neither need can be
        // starved forever when both are maxed out.
        boolean thirstTurn = ((now / Math.max(1, rules.checkIntervalTicks)) & 1L) == 0L;
        if (hunger < state.progress[SicknessType.WATER.ordinal()] || (hunger == state.progress[SicknessType.WATER.ordinal()] && thirstTurn)) {
            return false;
        }
        return super.canUse();
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (kind == SicknessRules.GrassKind.GRASS_BLOCK) {
            return state.is(Blocks.GRASS_BLOCK);
        }
        return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.eaten && this.isReachedTarget()) {
            this.eaten = true;
            if (!eatTargetBlock()) {
                // The target was eaten by another animal or changed underneath us: end this run
                // instead of idling on a dead target until the goal's own timeout.
                this.stop();
            }
        }
    }

    /**
     * Consumes the target block and quenches the grazing need.
     *
     * @return whether a block was actually eaten
     */
    private boolean eatTargetBlock() {
        Level level = animal.level();
        BlockPos pos = this.blockPos;
        BlockState state = level.getBlockState(pos);
        if (kind == SicknessRules.GrassKind.GRASS_BLOCK) {
            if (!state.is(Blocks.GRASS_BLOCK)) {
                return false;
            }
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 3);
        } else {
            if (state.is(Blocks.SHORT_GRASS)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            } else if (state.is(Blocks.TALL_GRASS)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                BlockPos other = level.getBlockState(pos.above()).is(Blocks.TALL_GRASS) ? pos.above()
                        : level.getBlockState(pos.below()).is(Blocks.TALL_GRASS) ? pos.below() : null;
                if (other != null) {
                    level.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
                }
            } else {
                return false;
            }
        }
        ((SicknessCap) animal).mme$sicknessState().grazeUntil =
                SicknessClock.now(level) + rules.grazeQuenchTicks;
        level.playSound(null, animal.getX(), animal.getY(), animal.getZ(),
                SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        return true;
    }

    @Override
    public double acceptedDistance() {
        return 2.5;
    }
}
