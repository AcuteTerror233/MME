package com.acuteterror233.mite.mixin.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for {@code BaseSpawner}: gives every monster spawner a lifetime of
 * {@value #SPAWN_LIMIT} spawned mobs, after which it empties itself.
 *
 * <p>The vanilla spawning logic is left completely untouched — no delay is rewritten, nothing is
 * cancelled. The only additions are a counter that increments when a mob is actually added to the
 * world, and an "empty the cage" step that runs once the counter reaches the limit.</p>
 *
 * <p>Emptying works by collapsing the spawner back into the state a freshly placed, unconfigured
 * spawner has: an empty {@code SpawnData} and an empty {@code SpawnPotentials} list. That state
 * needs no special-casing anywhere else — {@code serverTick} resolves the entity id, finds nothing,
 * and takes its own {@code delay() -> return} branch every cycle, while the client cannot build a
 * display entity and therefore stops rendering the spinning mob. The block itself stays in place,
 * so it can be refilled with a spawn egg later.</p>
 *
 * <p>Refilling (a spawn egg or {@code /data merge}) resets the counter, so a reactivated cage gets a
 * fresh quota instead of emptying itself again on the very next spawn.</p>
 */
@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerMixin {
    /** Mobs a spawner may produce before it empties itself. */
    @Unique
    private static final int SPAWN_LIMIT = 16;

    /** NBT key holding the counter, so a half-used spawner keeps its progress across restarts. */
    @Unique
    private static final String SPAWNED_COUNT_KEY = "MMESpawnedCount";

    /** Number of mobs this spawner has actually added to the world. */
    @Unique
    private int mme$spawnedCount;

    /** Position of the spawner block, refreshed every server tick and used when emptying it. */
    @Unique
    private BlockPos mme$pos;

    @Shadow
    private WeightedList<SpawnData> spawnPotentials;

    @Shadow
    private SpawnData nextSpawnData;

    /**
     * Refreshes the cached position so {@link #mme$emptyCage(ServerLevel)} can notify the client
     * without having to thread the position through the injection below.
     *
     * @param level the server level
     * @param pos   the spawner position
     * @param ci    callback info
     */
    @Inject(method = "serverTick", at = @At("HEAD"))
    private void mme$capturePos(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        this.mme$pos = pos;
    }

    /**
     * Counts mobs as they are really added to the world and empties the cage on the last one.
     *
     * <p>Wrapping {@code tryAddFreshEntityWithPassengers} rather than the loop body is what makes
     * the count mean "spawned" instead of "attempted": attempts rejected by the nearby-entity cap,
     * the spawn rule checks or the collision test return {@code false} and are not counted.</p>
     *
     * @param level  the level the entity is added to
     * @param entity the entity being added
     * @return whatever the vanilla call returned
     */
    @Redirect(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;tryAddFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean mme$countSpawn(ServerLevel level, Entity entity) {
        boolean added = level.tryAddFreshEntityWithPassengers(entity);
        if (added && ++this.mme$spawnedCount >= SPAWN_LIMIT) {
            this.mme$emptyCage(level);
        }
        return added;
    }

    /**
     * Collapses the spawner into the empty state: no spawn data and no spawn potentials, so it can
     * never resolve an entity to spawn again until it is refilled.
     *
     * @param level the server level holding the spawner
     */
    @Unique
    private void mme$emptyCage(ServerLevel level) {
        this.spawnPotentials = WeightedList.of();
        this.nextSpawnData = new SpawnData();
        BlockPos pos = this.mme$pos;
        if (pos == null) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        // Push the emptied data to tracking clients so the spinning mob disappears immediately
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        level.blockEntityChanged(pos);
    }

    /**
     * Resets the counter when a spawn egg (or {@code /data merge}) gives the spawner a new entity
     * type, so a refilled cage gets a full quota.
     *
     * @param type   the entity type being written
     * @param level  the level
     * @param random the level's random source
     * @param pos    the spawner position
     * @param ci     callback info
     */
    @Inject(method = "setEntityId", at = @At("HEAD"))
    private void mme$resetCountOnSetEntityId(EntityType<?> type, Level level, RandomSource random, BlockPos pos,
                                             CallbackInfo ci) {
        this.mme$spawnedCount = 0;
    }

    /**
     * Same reset for the component-based refill path ({@code TypedEntityData} carries the full
     * entity stack, including equipment and custom name).
     *
     * @param data   the entity data being written
     * @param level  the level
     * @param random the level's random source
     * @param pos    the spawner position
     * @param ci     callback info
     */
    @Inject(method = "setEntityData", at = @At("HEAD"))
    private void mme$resetCountOnSetEntityData(TypedEntityData<EntityType<?>> data, Level level, RandomSource random,
                                               BlockPos pos, CallbackInfo ci) {
        this.mme$spawnedCount = 0;
    }

    /**
     * Persists the counter next to the vanilla spawner data.
     *
     * @param out the NBT writer
     * @param ci  callback info
     */
    @Inject(method = "save", at = @At("TAIL"))
    private void mme$saveCount(ValueOutput out, CallbackInfo ci) {
        out.putInt(SPAWNED_COUNT_KEY, this.mme$spawnedCount);
    }

    /**
     * Restores the counter; absent keys default to zero, so spawners from older saves behave like
     * vanilla until they have produced their full quota.
     *
     * @param level the level
     * @param pos   the spawner position
     * @param in    the NBT reader
     * @param ci    callback info
     */
    @Inject(method = "load", at = @At("TAIL"))
    private void mme$loadCount(Level level, BlockPos pos, ValueInput in, CallbackInfo ci) {
        this.mme$spawnedCount = in.getIntOr(SPAWNED_COUNT_KEY, 0);
    }
}
