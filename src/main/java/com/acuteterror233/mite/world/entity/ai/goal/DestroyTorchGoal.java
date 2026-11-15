package com.acuteterror233.mite.world.entity.ai.goal;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/**
 * Destroy torch AI goal.
 * Extends {@link RemoveBlockGoal}, specifically removes torch blocks.
 */
public class DestroyTorchGoal extends RemoveBlockGoal {
    /** Targets the plain torch block with a 20-block search range; torch variants (soul/wall) are matched in {@link #isValidTarget}. */
    public DestroyTorchGoal(PathfinderMob mob, double speedModifier) {
        super(Blocks.TORCH, mob, speedModifier, 20);
    }

    /** Stone-hit sound while gnawing at the torch. */
    @Override
    public void playDestroyProgressSound(LevelAccessor levelAccessor, BlockPos blockPos) {
        playStoneSound(levelAccessor, blockPos, true, SoundSource.HOSTILE, 0.5F,
                0.9F + mob.getRandom().nextFloat() * 0.2F);
    }

    /** Stone-break sound when the torch is removed. */
    @Override
    public void playBreakSound(Level level, BlockPos blockPos) {
        playStoneSound(level, blockPos, false, SoundSource.BLOCKS, 0.7F,
                0.9F + level.getRandom().nextFloat() * 0.2F);
    }

    /**
     * Plays vanilla's stone hit or break sound.
     *
     * <p>26.4 moved block sounds out of flat {@code SoundEvents} constants and into the
     * {@code BlockSoundSet} registry, so the stone set is resolved from a stone block state instead
     * of a constant. Volume, pitch and sound source are the same as before the port.</p>
     *
     * @param level  the level to play in
     * @param pos    the block position to play at
     * @param hit    true for the hit sound, false for the break sound
     * @param source the sound source
     * @param volume the volume
     * @param pitch  the pitch
     */
    private static void playStoneSound(LevelAccessor level, BlockPos pos, boolean hit, SoundSource source,
                                       float volume, float pitch) {
        BlockSoundSet set = Blocks.STONE.defaultBlockState().getSounds(level);
        Optional<Holder<SoundEvent>> sound = hit ? set.hitSound() : set.breakSound();
        sound.ifPresent(holder -> level.playSound(null, pos, holder.value(), source, volume, pitch));
    }

    /** Accepts any torch variant (standing/wall, normal/soul) with 2 blocks of clear air above it. */
    @Override
    protected boolean isValidTarget(LevelReader levelReader, BlockPos blockPos) {
        ChunkAccess chunk = levelReader.getChunk(
                SectionPos.blockToSectionCoord(blockPos.getX()),
                SectionPos.blockToSectionCoord(blockPos.getZ()),
                ChunkStatus.FULL, false
        );
        return chunk != null && isTorch(chunk.getBlockState(blockPos))
                && chunk.getBlockState(blockPos.above()).isAir()
                && chunk.getBlockState(blockPos.above(2)).isAir();
    }

    /** @return a torch at/around {@code blockPos} (self, 4 horizontal neighbors, or 2 below), or {@code null}. */
    @Override
    protected BlockPos getPosWithBlock(BlockPos blockPos, BlockGetter blockGetter) {
        if (isTorch(blockGetter.getBlockState(blockPos))) {
            return blockPos;
        }
        BlockPos[] offsets = {blockPos.below(), blockPos.west(), blockPos.east(), blockPos.north(), blockPos.south(), blockPos.below().below()};
        for (BlockPos offset : offsets) {
            if (isTorch(blockGetter.getBlockState(offset))) {
                return offset;
            }
        }
        return null;
    }

    private static boolean isTorch(BlockState state) {
        return state.is(Blocks.TORCH)
                || state.is(Blocks.WALL_TORCH)
                || state.is(Blocks.SOUL_TORCH)
                || state.is(Blocks.SOUL_WALL_TORCH);
    }
}
