package org.valkyrienskies.mod.mixin.mod_compat.vanilla_renderer;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3d;
import org.joml.primitives.AABBdc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.valkyrienskies.core.api.ships.ClientShip;
import org.valkyrienskies.mod.client.render.ShipRenderProblems;
import org.valkyrienskies.mod.client.render.ShipSectionBox;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.config.ShipRenderer;
import org.valkyrienskies.mod.common.config.ShipRendererKt;
import org.valkyrienskies.mod.mixin.accessors.client.render.FrustumAccessor;
import org.valkyrienskies.mod.mixinducks.client.render.ChunkSectionsToRenderDuck;
import org.valkyrienskies.mod.mixinducks.client.render.IVSViewAreaMethods;
import org.valkyrienskies.mod.mixinducks.client.render.LevelRendererVanillaDuck;
import org.valkyrienskies.mod.mixinducks.mod_compat.vanilla_renderer.LevelRendererDuck;

@Mixin(value = LevelRenderer.class, priority = 999)
public abstract class MixinLevelRendererVanilla implements LevelRendererDuck, LevelRendererVanillaDuck {
    @Shadow
    @Final
    private ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;

    @Shadow
    private @Nullable ViewArea viewArea;

    @Shadow
    @Final
    private SectionOcclusionGraph sectionOcclusionGraph;

    /**
     * The ships in view, and where the sections of each end. Ship sections sit at the front of visibleSections, one ship
     * after the other, so the translucent pass, which walks the list backwards, draws them after the world like it
     * always has.
     */
    @Unique
    private final List<ClientShip> vs$shipsInView = new ArrayList<>();
    @Unique
    private final IntArrayList vs$shipEnds = new IntArrayList();
    // Kept around instead of made anew every frame
    @Unique
    private final ObjectArrayList<SectionRenderDispatcher.RenderSection> vs$foundSections = new ObjectArrayList<>();
    @Unique
    private final ObjectArrayList<SectionRenderDispatcher.RenderSection> vs$allSections = new ObjectArrayList<>();
    @Unique
    private final ShipSectionBox vs$sectionBox = new ShipSectionBox();
    @Unique
    private int vs$shipSectionCount = 0;
    @Unique
    private ClientShip vs$drawingShip = null;
    @Unique
    private int vs$sectionOffsetX;
    @Unique
    private int vs$sectionOffsetY;
    @Unique
    private int vs$sectionOffsetZ;

    /**
     * Fix the distance to render chunks, so that MC doesn't think ship chunks are too far away
     */
    @WrapOperation(
        method = "compileSections",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;distSqr(Lnet/minecraft/core/Vec3i;)D")
    )
    private double includeShipChunksInNearChunks(final BlockPos from, final Vec3i to, final Operation<Double> distSqr) {
        return VSGameUtilsKt.squaredDistanceBetweenInclShips(
            Minecraft.getInstance().level, from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ()
        );
    }

    @Override
    public void vs$setNeedsFrustumUpdate() {
        ((SectionOcclusionGraphAccessor) this.sectionOcclusionGraph).getNeedsFrustumUpdate().set(true);
    }

    @Inject(method = "clearVisibleSections", at = @At("HEAD"))
    private void forgetShipSections(final CallbackInfo ci) {
        vs$shipSectionCount = 0;
    }

    @Override
    public void vs$addShipVisibleChunks(final Frustum frustum) {
        // Take last frame's ship sections out first, the transforms changed since then
        if (vs$shipSectionCount != 0) {
            visibleSections.removeElements(0, vs$shipSectionCount);
            vs$shipSectionCount = 0;
        }
        vs$shipsInView.clear();
        vs$shipEnds.clear();

        final ClientLevel level = Minecraft.getInstance().level;
        if (viewArea == null || level == null) {
            return;
        }
        final IVSViewAreaMethods shipSections = (IVSViewAreaMethods) viewArea;
        final FrustumAccessor view = (FrustumAccessor) frustum;
        final ObjectArrayList<SectionRenderDispatcher.RenderSection> found = vs$foundSections;
        final ShipSectionBox box = vs$sectionBox;
        final int minSectionY = level.getMinSectionY();

        for (final ClientShip ship : VSGameUtilsKt.getShipObjectWorld(level).getLoadedShips()) {
            if (ShipRendererKt.getShipRenderer(ship) != ShipRenderer.VANILLA) {
                continue;
            }

            // Don't bother rendering the ship if its AABB isn't visible to the frustum
            final AABBdc shipBox = ship.getRenderAABB();
            if (view.callCubeInFrustum(shipBox.minX(), shipBox.minY(), shipBox.minZ(),
                shipBox.maxX(), shipBox.maxY(), shipBox.maxZ()) >= 0) {
                continue;
            }

            box.startShip(ship.getRenderTransform().getShipToWorld());
            final int before = found.size();
            ship.getActiveChunksSet().forEach((x, z) -> {
                final LevelChunkSection[] sections = level.getChunk(x, z).getSections();
                for (int i = 0; i < sections.length; i++) {
                    // Nearly all of a chunk's height is empty on a ship
                    if (sections[i].hasOnlyAir()) {
                        continue;
                    }
                    final int y = minSectionY + i;
                    box.moveTo(x, y, z);
                    if (view.callCubeInFrustum(box.getX() - box.getHalfX(), box.getY() - box.getHalfY(),
                        box.getZ() - box.getHalfZ(), box.getX() + box.getHalfX(), box.getY() + box.getHalfY(),
                        box.getZ() + box.getHalfZ()) >= 0) {
                        continue;
                    }
                    found.add(shipSections.vs$shipSection(SectionPos.asLong(x, y, z)));
                }
            });
            if (found.size() > before) {
                vs$shipsInView.add(ship);
                vs$shipEnds.add(found.size());
            }
        }

        if (!found.isEmpty()) {
            visibleSections.addAll(0, found);
            vs$shipSectionCount = found.size();
            found.clear();
        }
    }

    /**
     * Terrain shares one model view matrix per batch of draws, so the world and each ship are prepared as separate
     * batches. Ship sections sit at the front of visibleSections, this takes them out for the world and then gives
     * vanilla one ship at a time.
     */
    @Unique
    private ChunkSectionsToRender vs$prepareWithShips(final Matrix4fc modelView, final boolean respectTranslucentOrder,
        final Operation<ChunkSectionsToRender> original) {
        if (vs$drawingShip != null || vs$shipSectionCount == 0) {
            return original.call(modelView, respectTranslucentOrder);
        }
        // Ship sections should sit at the front of the list. If they somehow don't, draw the world without ships
        // this frame instead of crashing.
        if (vs$shipSectionCount > visibleSections.size()) {
            vs$shipSectionCount = 0;
            return original.call(modelView, respectTranslucentOrder);
        }

        final ObjectArrayList<SectionRenderDispatcher.RenderSection> allSections = vs$allSections;
        allSections.addAll(visibleSections);
        visibleSections.removeElements(0, vs$shipSectionCount);
        final ChunkSectionsToRender world;
        final List<ChunkSectionsToRender> ships = new ArrayList<>(vs$shipsInView.size());
        try {
            world = original.call(modelView, respectTranslucentOrder);
            try {
                int from = 0;
                for (int i = 0; i < vs$shipsInView.size(); i++) {
                    final int to = vs$shipEnds.getInt(i);
                    visibleSections.clear();
                    for (int j = from; j < to; j++) {
                        visibleSections.add(allSections.get(j));
                    }
                    from = to;
                    vs$drawingShip = vs$shipsInView.get(i);
                    // Ships go through the same path as the world. The section data of multi draw and of separate draws
                    // share one storage, and writing the other kind closes it, along with the world's section data.
                    ships.add(original.call(vs$beginShip(vs$drawingShip, modelView), respectTranslucentOrder));
                }
            } catch (final RuntimeException e) {
                // Leave the ships out of this frame rather than take the whole game down
                ShipRenderProblems.report("Couldn't prepare ship terrain", e);
                ships.clear();
            }
        } finally {
            // Put the list back the way it was, even if something went wrong
            vs$drawingShip = null;
            visibleSections.clear();
            visibleSections.addAll(allSections);
            allSections.clear();
        }
        ((ChunkSectionsToRenderDuck) world).vs$setShipRenders(ships);
        return world;
    }

    @WrapMethod(method = "prepareChunkRenders")
    private ChunkSectionsToRender vs$prepareChunkRenders(final Matrix4fc modelView, final boolean respectTranslucentOrder,
        final Operation<ChunkSectionsToRender> original) {
        return vs$prepareWithShips(modelView, respectTranslucentOrder, original);
    }

    @WrapMethod(method = "prepareChunkRendersIndirect")
    private ChunkSectionsToRender vs$prepareChunkRendersIndirect(final Matrix4fc modelView,
        final boolean respectTranslucentOrder, final Operation<ChunkSectionsToRender> original) {
        return vs$prepareWithShips(modelView, respectTranslucentOrder, original);
    }

    /**
     * The terrain shader computes Position + (ChunkPosition - CameraBlockPos) + CameraOffset, and shipyard coordinates
     * are far too big to survive that in floats. Ship sections are handed positions relative to where the camera is in
     * ship space instead, which also keeps fog distances right. The matrix is built in doubles and only the small
     * camera relative result is converted to floats.
     */
    @Unique
    private Matrix4f vs$beginShip(final ClientShip ship, final Matrix4fc modelView) {
        final Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
        final Matrix4dc shipToWorld = ship.getRenderTransform().getShipToWorld();
        final Vector3d cameraInShip = ship.getRenderTransform().getWorldToShip()
            .transformPosition(camera.x, camera.y, camera.z, new Vector3d());

        final int camBlockX = Mth.floor(camera.x);
        final int camBlockY = Mth.floor(camera.y);
        final int camBlockZ = Mth.floor(camera.z);
        final int shipBlockX = Mth.floor(cameraInShip.x);
        final int shipBlockY = Mth.floor(cameraInShip.y);
        final int shipBlockZ = Mth.floor(cameraInShip.z);

        vs$sectionOffsetX = camBlockX - shipBlockX;
        vs$sectionOffsetY = camBlockY - shipBlockY;
        vs$sectionOffsetZ = camBlockZ - shipBlockZ;

        final Matrix4d shipToCamera = new Matrix4d()
            .translation(-camera.x, -camera.y, -camera.z)
            .mul(shipToWorld)
            .translate(
                shipBlockX - (camBlockX - camera.x),
                shipBlockY - (camBlockY - camera.y),
                shipBlockZ - (camBlockZ - camera.z)
            );

        return new Matrix4f(modelView).mul(new Matrix4f(shipToCamera));
    }

    @WrapOperation(
        method = "extractSectionDrawGroups",
        at = @At(value = "NEW", target = "(IIIFII)Lnet/minecraft/client/renderer/DynamicGpuData$ChunkSectionInfo;")
    )
    private DynamicGpuData.ChunkSectionInfo vs$shipSectionInfo(final int x, final int y, final int z,
        final float visibility, final int bufferStart, final int bakedBufferStart,
        final Operation<DynamicGpuData.ChunkSectionInfo> original) {
        if (vs$drawingShip == null) {
            return original.call(x, y, z, visibility, bufferStart, bakedBufferStart);
        }
        return original.call(x + vs$sectionOffsetX, y + vs$sectionOffsetY, z + vs$sectionOffsetZ, visibility, bufferStart,
            bakedBufferStart);
    }
}
