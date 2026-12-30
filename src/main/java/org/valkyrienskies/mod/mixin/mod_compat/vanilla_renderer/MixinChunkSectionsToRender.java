package org.valkyrienskies.mod.mixin.mod_compat.vanilla_renderer;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.List;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.oit.OitStage;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.valkyrienskies.mod.client.render.ShipRenderProblems;
import org.valkyrienskies.mod.mixinducks.client.render.ChunkSectionsToRenderDuck;

/**
 * Terrain uses one model view matrix per batch of draws, so every ship is its own batch, drawn right after the world.
 * All terrain drawing goes through renderLayers, which covers solid, translucent and order independent transparency.
 */
@Mixin(ChunkSectionsToRender.class)
public abstract class MixinChunkSectionsToRender implements ChunkSectionsToRenderDuck {
    @Unique
    private List<ChunkSectionsToRender> vs$shipRenders = List.of();


    @Shadow
    public abstract void renderLayers(ChunkSectionLayer[] layers, GpuSampler sampler, RenderPass renderPass,
        GpuTextureView atlas, GpuTextureView lightmap,
        ChunkSectionsToRender.@Nullable ImprovedFogTextures improvedFog, boolean wireframe,
        @Nullable OitStage oitStage, boolean waterMask);

    @Override
    public void vs$setShipRenders(final List<ChunkSectionsToRender> shipRenders) {
        this.vs$shipRenders = shipRenders;
    }

    @Inject(method = "renderLayers", at = @At("TAIL"))
    private void renderShips(final ChunkSectionLayer[] layers, final GpuSampler sampler, final RenderPass renderPass,
        final GpuTextureView atlas, final GpuTextureView lightmap,
        final ChunkSectionsToRender.@Nullable ImprovedFogTextures improvedFog, final boolean wireframe,
        final @Nullable OitStage oitStage, final boolean waterMask, final CallbackInfo ci) {
        for (final ChunkSectionsToRender ship : vs$shipRenders) {
            try {
                ship.renderLayers(layers, sampler, renderPass, atlas, lightmap, improvedFog, wireframe, oitStage, waterMask);
            } catch (final IllegalStateException e) {
                // A ship that can't be drawn this frame is left out, the game keeps going
                ShipRenderProblems.report("Couldn't draw a ship", e);
            }
        }
    }
}
