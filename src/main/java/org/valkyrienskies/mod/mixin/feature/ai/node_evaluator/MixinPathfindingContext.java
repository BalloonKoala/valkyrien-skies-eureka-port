package org.valkyrienskies.mod.mixin.feature.ai.node_evaluator;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.valkyrienskies.mod.common.util.PathRegionShipsProvider;

@Mixin(PathfindingContext.class)
public class MixinPathfindingContext {
    @Shadow
    @Final
    private CollisionGetter level;

    /**
     * Lets mobs find their way over ships. What the world has at a block still comes from the game's own cache, ships
     * are added on top of it because they move.
     */
    @ModifyReturnValue(method = "getPathTypeFromState", at = @At("RETURN"))
    private PathType vs$addShips(final PathType inWorld, @Local(argsOnly = true, ordinal = 0) final int x,
        @Local(argsOnly = true, ordinal = 1) final int y, @Local(argsOnly = true, ordinal = 2) final int z) {
        if (!(level instanceof final PathRegionShipsProvider region)) {
            return inWorld;
        }
        return region.getPathShips().pathType(x, y, z, inWorld);
    }
}
