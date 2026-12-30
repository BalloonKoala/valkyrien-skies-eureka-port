package org.valkyrienskies.mod.mixin.accessors.client.render;

import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Frustum.class)
public interface FrustumAccessor {
    /** Negative when the box is at least partly in view. */
    @Invoker("cubeInFrustum")
    int callCubeInFrustum(double minX, double minY, double minZ, double maxX, double maxY, double maxZ);
}
