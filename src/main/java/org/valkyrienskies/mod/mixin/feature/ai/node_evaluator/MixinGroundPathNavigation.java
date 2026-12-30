package org.valkyrienskies.mod.mixin.feature.ai.node_evaluator;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.valkyrienskies.mod.common.util.ShipSurface;

@Mixin(GroundPathNavigation.class)
public abstract class MixinGroundPathNavigation extends PathNavigation {

    private MixinGroundPathNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }

    /**
     * A place on a deck is on the deck, not on the ground or the seabed below the ship.
     */
    @Inject(method = "findSurfacePosition", at = @At("HEAD"), cancellable = true)
    private void vs$findOnShip(final LevelChunk chunk, final BlockPos pos, final int reachRange,
        final CallbackInfoReturnable<BlockPos> cir) {
        final BlockPos onShip = ShipSurface.find(this.level, pos);
        if (onShip != null) {
            cir.setReturnValue(onShip);
        }
    }
}
