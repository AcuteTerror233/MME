package com.acuteterror233.mite.world.entity;

/**
 * Tunables for the dropped-item fire mechanic implemented by {@code ItemEntityMixin}.
 *
 * <p>Vanilla destroys a dropped item on the first tick of fire damage. MME replaces that with a
 * fuse: the item is locked out of pickup, and the outcome is decided when the fuse runs out or when
 * something douses it. Keeping every number here means the whole mechanic can be retuned without
 * touching the state machine, and that the mixin stays readable.</p>
 */
public final class ItemBurnRules {
    private ItemBurnRules() {
    }

    /** Ticks the item burns before the first judgement; 40 ticks is two seconds. */
    public static final int FUSE_TICKS = 40;

    /** Extra ticks granted once when a player is close enough to save the item at the first judgement. */
    public static final int EXTENSION_TICKS = 40;

    /** Pickup lock applied after the item is doused; 25 ticks is 1.25 seconds. */
    public static final int PICKUP_COOLDOWN_TICKS = 25;

    /**
     * Fire ticks applied to the items a burning mob drops. Eight seconds matches vanilla ignition
     * length; the fuse resolves long before the fire runs out, so the number only decides how long a
     * survivor keeps its flames after being saved.
     */
    public static final int BURNING_DROP_FIRE_TICKS = 160;

    /** Save chance at the moment the item ignites, and the ceiling of the water-douse curve. */
    public static final double MAX_SAVE_CHANCE = 0.70;

    /** Save chance once the fuse has burned out completely, and the floor of the water-douse curve. */
    public static final double MIN_SAVE_CHANCE = 0.30;

    /** Lowest multiplier applied to the save chance when turning it into a kept-item ratio. */
    public static final double STACK_JITTER_MIN = 0.75;

    /** Highest multiplier applied to the save chance when turning it into a kept-item ratio. */
    public static final double STACK_JITTER_MAX = 1.25;

    /**
     * How stale a pickup-range probe may be and still count as "a player is in range".
     *
     * <p>The probe is recorded by {@code ItemEntity.playerTouch}, which vanilla only calls for items
     * inside the player's own pickup scan box, so this is the real pickup range including anything a
     * mod does to it. A small tolerance absorbs the fact that item ticks and player ticks are not
     * ordered relative to each other.</p>
     */
    public static final int PICKUP_PROBE_TOLERANCE_TICKS = 2;
}
