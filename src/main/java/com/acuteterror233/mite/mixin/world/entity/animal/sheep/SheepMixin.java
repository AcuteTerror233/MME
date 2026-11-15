package com.acuteterror233.mite.mixin.world.entity.animal.sheep;

import com.acuteterror233.mite.world.entity.ai.goal.DrinkGoal;
import com.acuteterror233.mite.world.entity.ai.goal.GrazeGoal;
import com.acuteterror233.mite.world.entity.ai.goal.SeekLightGoal;
import com.acuteterror233.mite.world.entity.ai.goal.SicknessCheckGoal;
import com.acuteterror233.mite.world.entity.ai.sickness.AnimalSicknessLogic;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessAttach;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessCap;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessRules;
import com.acuteterror233.mite.world.entity.ai.sickness.SicknessState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for {@code Sheep} — thirst, light, crowding and grazing sickness needs (eats
 * grass blocks into dirt), sickness persistence, no wool regrowth while sick, and no
 * drops while sick. The vanilla wool-eating {@code EatBlockGoal} keeps running in
 * parallel.
 */
@Mixin(Sheep.class)
public abstract class SheepMixin extends Animal implements SicknessCap {
    /** Per-sheep sickness bookkeeping. */
    @Unique
    private final SicknessState mme$sickness = new SicknessState();

    protected SheepMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    /** {@code SicknessCap} duck accessor for this sheep's sickness state. */
    @Override
    public SicknessState mme$sicknessState() {
        return mme$sickness;
    }

    /** Registers the graze, thirst, light-seeking and check goals after vanilla goals. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mme$registerSicknessGoals(EntityType<? extends Sheep> type, Level level, CallbackInfo ci) {
        SicknessRules rules = SicknessRules.get();
        if (!SicknessAttach.isEnabledFor(this, mme$sickness)) {
            return;
        }
        this.goalSelector.addGoal(3, new GrazeGoal((Animal) (Object) this, rules, SicknessRules.GrassKind.GRASS_BLOCK));
        this.goalSelector.addGoal(3, new DrinkGoal((Animal) (Object) this, rules));
        this.goalSelector.addGoal(5, new SeekLightGoal((Animal) (Object) this, rules));
        this.goalSelector.addGoal(9, new SicknessCheckGoal((Animal) (Object) this));
    }

    /** Persists sickness data alongside the vanilla save data. */
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void mme$saveSickness(ValueOutput output, CallbackInfo ci) {
        SicknessAttach.save(mme$sickness, output);
    }

    /** Restores sickness data alongside the vanilla save data. */
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void mme$loadSickness(ValueInput input, CallbackInfo ci) {
        SicknessAttach.load(this, mme$sickness, input);
    }

    /**
     * A sick adult sheep does not regrow wool from eating grass: the vanilla {@code ate()}
     * (wool regrow + growth acceleration) is skipped entirely while sick. Lambs are exempt —
     * {@code ate()} also drives their {@code ageUp}, so cancelling it would freeze their growth.
     * The sickness system's own {@code GrazeGoal} satisfies the grazing need independently.
     */
    @Inject(method = "ate", at = @At("HEAD"), cancellable = true)
    private void mme$stopWoolRegrowthWhileSick(CallbackInfo ci) {
        if (AnimalSicknessLogic.isSick(this) && !this.isBaby()) {
            ci.cancel();
        }
    }

    /**
     * A sick animal yields nothing on death; the vanilla loot path is skipped entirely.
     */
    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource damageSource) {
        if (SicknessAttach.suppressesLoot(this)) {
            return;
        }
        super.dropAllDeathLoot(level, damageSource);
    }
}
