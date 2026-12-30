package org.valkyrienskies.mod.mixin.feature.ai.node_evaluator;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.valkyrienskies.mod.common.util.PathRegionShips;
import org.valkyrienskies.mod.common.util.PathRegionShipsProvider;

@Mixin(PathNavigationRegion.class)
public class MixinPathNavigationRegion implements PathRegionShipsProvider {
    @Shadow
    @Final
    protected int centerX;
    @Shadow
    @Final
    protected int centerZ;
    @Shadow
    @Final
    protected ChunkAccess[][] chunks;
    @Shadow
    @Final
    protected Level level;

    @Unique
    private PathRegionShips vs$pathShips = null;

    @NotNull
    @Override
    public PathRegionShips getPathShips() {
        if (vs$pathShips == null) {
            final int minX = centerX << 4;
            final int minZ = centerZ << 4;
            vs$pathShips = new PathRegionShips(level, minX, minZ,
                minX + (chunks.length << 4), minZ + ((chunks.length == 0 ? 0 : chunks[0].length) << 4));
        }
        return vs$pathShips;
    }
}
