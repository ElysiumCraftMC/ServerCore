package me.wesley1808.servercore.mixin.optimizations.sync_loads;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.wesley1808.servercore.common.utils.ChunkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Level.class)
public class LevelMixin {

    // Don't load chunks for comparator updates.
    // Vanilla only checks the ticket level here, which doesn't mean that the chunk has finished loading.
    @WrapOperation(
            method = "updateNeighbourForOutputSignal",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;hasChunkAt(Lnet/minecraft/core/BlockPos;)Z"
            )
    )
    private boolean servercore$onlyUpdateIfLoaded(Level level, BlockPos pos, Operation<Boolean> original) {
        return original.call(level, pos) && ChunkManager.hasChunk(level, pos);
    }

    // Vanilla doesn't check anything when looking for comparators behind a solid block.
    @WrapOperation(
            method = "updateNeighbourForOutputSignal",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
                    ordinal = 1
            )
    )
    private BlockState servercore$onlyLookBehindIfLoaded(Level level, BlockPos pos, Operation<BlockState> original) {
        return ChunkManager.hasChunk(level, pos) ? original.call(level, pos) : Blocks.AIR.defaultBlockState();
    }
}
