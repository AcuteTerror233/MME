package com.acuteterror233.mite.world.entity.ai.goal;

import com.acuteterror233.mite.world.entity.ai.sickness.SicknessCap;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessClock;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessRules;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessState;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Move-to-block goal that walks a thirsty animal to the nearest water source. The
 * drink itself is handled by the detection loop once the animal stands next to water (water
 * within 2 blocks horizontally and 1 vertically). The goal only starts once the thirst
 * progress reaches {@code rules.goalTriggerThreshold} and the quench timer has expired.
 */
public class DrinkGoal extends MoveToBlockGoal {
    private final Animal animal;
    private final SicknessRules rules;

    /**
     * @param animal the thirsty animal
     * @param rules  shared sickness configuration
     */
    public DrinkGoal(Animal animal, SicknessRules rules) {
        super(animal, rules.needGoalSpeed, rules.waterSearchRange, 4);
        this.animal = animal;
        this.rules = rules;
    }

    @Override
    public boolean canUse() {
        SicknessState state = ((SicknessCap) animal).mme$sicknessState();
        long now = SicknessClock.now(animal.level());
        int thirst = state.progress[SicknessType.WATER.ordinal()];
        int hunger = state.progress[SicknessType.GRASS.ordinal()];
        if (now < state.waterUntil || thirst < rules.goalTriggerThreshold) {
            return false;
        }
        // Thirst and hunger share priority 3 and both drive movement, so only the more urgent need
        // may run. Ties alternate per check window: always preferring water would starve grazing
        // forever once both needs are maxed out and no water is reachable.
        boolean thirstTurn = ((now / Math.max(1, rules.checkIntervalTicks)) & 1L) == 0L;
        if (thirst < hunger || (thirst == hunger && !thirstTurn)) {
            return false;
        }
        return super.canUse();
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(Blocks.WATER);
    }
}
