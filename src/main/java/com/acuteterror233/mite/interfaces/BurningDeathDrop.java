package com.acuteterror233.mite.interfaces;

/**
 * Duck interface for {@code LivingEntity}, exposing whether the entity died while burning.
 *
 * <p>The item entities a mob drops are spawned inside {@code Entity.spawnAtLocation}, which lives
 * on the superclass and has no idea whether the caller is a dying mob or a player dropping a stack
 * mid-fight. This flag bridges the two: {@code LivingEntityMixin} sets it in {@code die}, and
 * {@code EntityMixin} reads it when a drop is actually created.</p>
 */
public interface BurningDeathDrop {
    /**
     * @return true when this entity died while burning, so its drops should spawn on fire
     */
    boolean MME$DiedBurning();
}
