package com.example.bloxfruits.flame;

import com.example.bloxfruits.fruit.TempBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

/** Looks burnt, never spreads fire. Lifetime and restoration are handled by TempBlocks. */
public class ScorchedGroundBlock extends Block {
    public ScorchedGroundBlock() {
        super(Properties.of().strength(1f).noLootTable().pushReaction(PushReaction.BLOCK)
                .lightLevel(s -> 7).sound(SoundType.NETHERRACK));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + random.nextDouble(), pos.getY() + 1.05,
                    pos.getZ() + random.nextDouble(), 0, 0.02, 0);
    }
}
