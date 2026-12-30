package org.valkyrienskies.mod.mixinducks.client.render;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

public interface IVSViewAreaMethods {
    void unloadChunk(int chunkX, int chunkZ);

    /** The render section at a section position that's known to be on a ship. */
    SectionRenderDispatcher.RenderSection vs$shipSection(long sectionPos);
}
