package com.acuteterror233.mite.mixin.world.entity.item;

import com.acuteterror233.mite.interfaces.ItemBurnState;
import com.acuteterror233.mite.world.entity.ItemBurnRules;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Mixin for {@code ItemEntity}: halves the falling gravity of feathers, and replaces vanilla's
 * instant destruction of burning items with a fuse that can be beaten.
 *
 * <p>Vanilla destroys a dropped item on the first fire damage tick, which leaves the player no way to
 * react. MME instead starts a {@value ItemBurnRules#FUSE_TICKS} tick fuse when fire damage lands, and
 * decides the item's fate only when the fuse runs out or something douses it:</p>
 * <ul>
 *   <li><b>Lockout.</b> The fuse calls {@code setNeverPickUp()}, which blocks both player pickup and
 *       merging into a clean neighbouring pile. Hoppers and MME's animals ignore the vanilla pickup
 *       delay, so they are filtered separately through {@link ItemBurnState}.</li>
 *   <li><b>Doused early.</b> Fire is gone (water, rain, powder snow, or the fire simply running out)
 *       while the fuse is still burning: the judgement happens immediately, and the save chance
 *       interpolates with how long the item had been burning —
 *       {@value ItemBurnRules#MAX_SAVE_CHANCE} at ignition down to
 *       {@value ItemBurnRules#MIN_SAVE_CHANCE} when the fuse is spent.</li>
 *   <li><b>Fuse expired, someone nearby.</b> The first expiry grants one
 *       {@value ItemBurnRules#EXTENSION_TICKS} tick extension. Walking away does not cancel it, but
 *       the final judgement still requires a player to be in range at that moment, otherwise the item
 *       burns.</li>
 *   <li><b>Final judgement.</b> A smoking recipe gives {@value ItemBurnRules#MAX_SAVE_CHANCE}; without
 *       one the item has {@value ItemBurnRules#MIN_SAVE_CHANCE}. A saved item with a recipe is
 *       converted into the cooked result, exactly as if the item had been smoked.</li>
 * </ul>
 *
 * <p>Pickup range is never measured with a hardcoded radius. The distance test is replaced by a probe
 * recorded in {@code playerTouch}, which vanilla only calls for items inside the player's own pickup
 * scan box ({@code getBoundingBox().inflate(1.0, 0.5, 1.0)}, or the merged player/vehicle box). Any
 * mod that changes that range — or adds vehicles, or rescales the player — is followed for free.</p>
 *
 * <p>Stacked items are not rolled one by one. A single roll decides whether the pile survives at all;
 * on a save the save chance is multiplied by a
 * {@value ItemBurnRules#STACK_JITTER_MIN}–{@value ItemBurnRules#STACK_JITTER_MAX} jitter and used as
 * the kept ratio, so a stack of sixteen saves somewhere between eight and fourteen items instead of
 * averaging out to the same number every time.</p>
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity implements ItemBurnState {

    /**
     * Mixin classes extend the target's superclass so the inherited members resolve at compile
     * time; the constructor only exists to satisfy {@code Entity}'s own signature.
     *
     * @param type  entity type
     * @param level the level
     */
    protected ItemEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Feathers fall at half the default item gravity; other items are unchanged. */
    @Inject(method = "getDefaultGravity", at = @At("RETURN"), cancellable = true)
    protected void getDefaultGravity(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(cir.getReturnValue() / (getItem().is(Items.FEATHER) ? 2 : 1));
    }

    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    public abstract void setItem(ItemStack stack);

    @Shadow
    public abstract void setPickUpDelay(int delay);

    @Shadow
    public abstract void setNeverPickUp();

    /** Ticks elapsed on the current fuse; {@code -1} means the item is not burning. */
    @Unique
    private int mme$fuseTicks = -1;

    /** Whether the single extension has already been granted; the fuse may only be extended once. */
    @Unique
    private boolean mme$fuseExtended;

    /** Last game time a player's pickup scan touched this item, or {@link Long#MIN_VALUE} if never. */
    @Unique
    private long mme$lastPickupProbe = Long.MIN_VALUE;

    @Override
    public boolean MME$IsBurning() {
        return this.mme$fuseTicks >= 0;
    }

    /**
     * Starts the fuse on fire damage and swallows the damage, so the vanilla destroy branch never
     * runs.
     *
     * <p>Fire damage reaches this method from two places — the fire block's {@code entityInside} and
     * the periodic on-fire tick — and both are handled here, which is why no other fire hook is
     * needed. A second hit while the fuse is already running is ignored: the fuse is neither refreshed
     * nor extended by repeated damage.</p>
     *
     * @param level  the server level
     * @param source the damage source
     * @param amount the damage amount
     * @param cir    return callback; always returns false for handled fire damage
     */
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void mme$igniteOnFireDamage(ServerLevel level, DamageSource source, float amount,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (!source.is(DamageTypeTags.IS_FIRE) || this.getItem().isEmpty()) {
            return;
        }
        // Fire-resistant items (netherite scrap and friends) keep the vanilla immunity.
        if (!this.getItem().canBeHurtBy(source)) {
            return;
        }
        if (this.mme$fuseTicks < 0) {
            this.mme$fuseTicks = 0;
            this.mme$fuseExtended = false;
            this.mme$lastPickupProbe = Long.MIN_VALUE;
            this.setNeverPickUp();
        }
        cir.setReturnValue(false);
    }

    /**
     * Advances the fuse and runs whichever judgement is due.
     *
     * <p>The douse check is skipped on the ignition tick itself: the item is ticked before the fire
     * block ignites it, so its fire state is still false at that point and checking it would resolve
     * the fuse at zero progress every time.</p>
     *
     * @param ci injection callback (unused)
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void mme$tickFuse(CallbackInfo ci) {
        if (this.mme$fuseTicks < 0 || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.mme$fuseTicks > 0 && !this.isOnFire()) {
            this.mme$doused(level);
            return;
        }
        if (++this.mme$fuseTicks >= ItemBurnRules.FUSE_TICKS) {
            this.mme$fuseExpired(level);
        }
    }

    /**
     * Records that a player's pickup scan reached this item, and blocks the pickup while burning.
     *
     * <p>Vanilla only calls this from {@code Player.touch}, which in turn only runs for entities
     * inside the player's pickup scan box. Recording the tick here therefore measures the real pickup
     * range instead of a hardcoded one, and it is the only signal the fuse uses.</p>
     *
     * @param player the player reaching for the item
     * @param ci     injection callback
     */
    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void mme$probePickupRange(Player player, CallbackInfo ci) {
        if (this.level().isClientSide()) {
            return;
        }
        this.mme$lastPickupProbe = this.level().getGameTime();
        if (this.mme$fuseTicks >= 0) {
            ci.cancel();
        }
    }

    /**
     * @param output the entity save output
     * @param ci     injection callback
     */
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void mme$saveFuse(ValueOutput output, CallbackInfo ci) {
        if (this.mme$fuseTicks >= 0) {
            output.putInt("MME_BurnFuseTicks", this.mme$fuseTicks);
            output.putBoolean("MME_BurnFuseExtended", this.mme$fuseExtended);
        }
    }

    /**
     * @param input the entity save input
     * @param ci    injection callback
     */
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void mme$loadFuse(ValueInput input, CallbackInfo ci) {
        int ticks = input.getIntOr("MME_BurnFuseTicks", -1);
        this.mme$fuseTicks = Math.max(ticks, -1);
        this.mme$fuseExtended = input.getBooleanOr("MME_BurnFuseExtended", false);
        this.mme$lastPickupProbe = Long.MIN_VALUE;
        if (this.mme$fuseTicks >= 0) {
            // The pickup lock lives in a vanilla field that is restored too, but re-applying it keeps
            // the invariant "burning implies locked" independent of save details.
            this.setNeverPickUp();
        }
    }

    /**
     * Resolves the fuse because the fire went out early, with a chance that falls off as the item
     * burns.
     *
     * @param level the server level
     */
    @Unique
    private void mme$doused(ServerLevel level) {
        double progress = Math.clamp(this.mme$fuseTicks / (double) ItemBurnRules.FUSE_TICKS, 0.0D, 1.0D);
        double chance = ItemBurnRules.MAX_SAVE_CHANCE
                - (ItemBurnRules.MAX_SAVE_CHANCE - ItemBurnRules.MIN_SAVE_CHANCE) * progress;
        this.mme$resolve(level, chance);
    }

    /**
     * Handles the fuse running out: extend once if a player is close enough to intervene, otherwise
     * judge.
     *
     * <p>The extension is granted once and is not revoked when the player walks away — the second
     * window always runs its full length. The final judgement, however, only succeeds while a player
     * is still in range, so leaving during the extension is not a way to escape.</p>
     *
     * @param level the server level
     */
    @Unique
    private void mme$fuseExpired(ServerLevel level) {
        if (!this.mme$fuseExtended) {
            if (!this.mme$playerInPickupRange(level)) {
                this.mme$burnUp(level);
                return;
            }
            this.mme$fuseExtended = true;
            this.mme$fuseTicks = 0;
            return;
        }
        if (!this.mme$playerInPickupRange(level)) {
            this.mme$burnUp(level);
            return;
        }
        boolean hasRecipe = this.mme$findSmokingRecipe(level, this.getItem()).isPresent();
        this.mme$resolve(level, hasRecipe ? ItemBurnRules.MAX_SAVE_CHANCE : ItemBurnRules.MIN_SAVE_CHANCE);
    }

    /**
     * Rolls the outcome and applies it: either the pile burns away, or part of it survives — converted
     * through the smoking recipe when one exists — and becomes pickable again after a short delay.
     *
     * @param level      the server level
     * @param saveChance probability that the pile survives at all
     */
    @Unique
    private void mme$resolve(ServerLevel level, double saveChance) {
        ItemStack stack = this.getItem();
        Optional<RecipeHolder<SmokingRecipe>> recipe = this.mme$findSmokingRecipe(level, stack);
        this.mme$fuseTicks = -1;
        this.mme$fuseExtended = false;

        if (this.random.nextDouble() >= saveChance) {
            this.mme$burnUp(level);
            return;
        }

        int kept = this.mme$survivingCount(stack.getCount(), saveChance);
        ItemStack result = recipe
                .map(holder -> this.mme$smoke(holder.value(), stack, kept))
                .orElseGet(() -> stack.copyWithCount(kept));

        this.clearFire();
        this.mme$replaceStack(level, result);
        this.setPickUpDelay(ItemBurnRules.PICKUP_COOLDOWN_TICKS);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.7F, 1.4F);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.25D, this.getZ(),
                6, 0.15D, 0.15D, 0.15D, 0.01D);
    }

    /**
     * Turns the save chance into a number of items that survive.
     *
     * <p>Rolling per item would average out every pile to the same size, so the chance is instead
     * multiplied by a jitter and used as a ratio of the pile. The result is rounded and clamped to at
     * least one item, because reaching this method already means the pile won its save roll.</p>
     *
     * @param count      items in the pile
     * @param saveChance probability that the pile survives
     * @return how many items are kept, between 1 and {@code count}
     */
    @Unique
    private int mme$survivingCount(int count, double saveChance) {
        double jitter = ItemBurnRules.STACK_JITTER_MIN
                + this.random.nextDouble() * (ItemBurnRules.STACK_JITTER_MAX - ItemBurnRules.STACK_JITTER_MIN);
        double ratio = Math.clamp(saveChance * jitter, 0.0D, 1.0D);
        return Math.clamp((int) Math.round(count * ratio), 1, count);
    }

    /**
     * @param recipe the smoking recipe the item matches
     * @param input  the burning pile
     * @param kept   how many items survived
     * @return the cooked result for the surviving items
     */
    @Unique
    private ItemStack mme$smoke(SmokingRecipe recipe, ItemStack input, int kept) {
        ItemStack cooked = recipe.assemble(new SingleRecipeInput(input.copyWithCount(1)));
        if (cooked.isEmpty()) {
            return input.copyWithCount(kept);
        }
        // Deliberately not clamped to the max stack size: mme$replaceStack splits the overflow into
        // extra piles, so a multi-output recipe does not silently lose items.
        return cooked.copyWithCount(cooked.getCount() * kept);
    }

    /**
     * Writes the surviving pile back onto this entity, spilling the overflow as extra piles so no
     * item is lost when the cooked result exceeds one stack.
     *
     * @param level the server level
     * @param stack the new contents
     */
    @Unique
    private void mme$replaceStack(ServerLevel level, ItemStack stack) {
        int max = stack.getMaxStackSize();
        if (stack.getCount() <= max) {
            this.setItem(stack);
            return;
        }
        ItemStack remaining = stack.copy();
        this.setItem(remaining.split(max));
        while (!remaining.isEmpty()) {
            ItemStack pile = remaining.split(Math.min(max, remaining.getCount()));
            ItemEntity extra = new ItemEntity(level, this.getX(), this.getY(), this.getZ(), pile);
            extra.setPickUpDelay(ItemBurnRules.PICKUP_COOLDOWN_TICKS);
            level.addFreshEntity(extra);
        }
    }

    /**
     * @param level the server level
     * @param stack the pile to test
     * @return the smoking recipe for the pile, if it can be smoked
     */
    @Unique
    private Optional<RecipeHolder<SmokingRecipe>> mme$findSmokingRecipe(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty() || !level.recipeAccess().propertySet(RecipePropertySet.SMOKER_INPUT).test(stack)) {
            return Optional.empty();
        }
        return level.recipeAccess().getRecipeFor(RecipeType.SMOKING, new SingleRecipeInput(stack), level);
    }

    /**
     * @param level the server level
     * @return whether a player's pickup scan reached this item within the tolerance window
     */
    @Unique
    private boolean mme$playerInPickupRange(ServerLevel level) {
        if (this.mme$lastPickupProbe == Long.MIN_VALUE) {
            // No probe yet; subtracting the sentinel would overflow and read as "in range".
            return false;
        }
        return level.getGameTime() - this.mme$lastPickupProbe
                <= ItemBurnRules.PICKUP_PROBE_TOLERANCE_TICKS;
    }

    /**
     * Destroys the pile the way vanilla would, so item components that care about destruction still
     * fire.
     *
     * @param level the server level
     */
    @Unique
    private void mme$burnUp(ServerLevel level) {
        this.mme$fuseTicks = -1;
        this.mme$fuseExtended = false;
        this.getItem().onDestroyed((ItemEntity) (Object) this);
        this.discard();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.25D, this.getZ(),
                4, 0.2D, 0.2D, 0.2D, 0.01D);
    }
}
