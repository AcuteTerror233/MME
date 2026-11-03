package com.acuteterror233.mite.interfaces;

/**
 * Duck interface for {@code ItemEntity}, exposing whether the item is currently inside MME's burn
 * fuse.
 *
 * <p>A burning item is locked out of pickup, so every other pickup path in the game has to skip it
 * as well or the lock can be bypassed: hoppers ignore the vanilla pickup delay entirely, and MME's
 * own animals eat dropped food straight off the ground. Those call sites only have an
 * {@code ItemEntity} reference, so the state is exposed here instead of through a cast to the
 * mixin.</p>
 */
public interface ItemBurnState {
    /**
     * @return true while the item is counting down its burn fuse and must not be picked up
     */
    boolean MME$IsBurning();
}
