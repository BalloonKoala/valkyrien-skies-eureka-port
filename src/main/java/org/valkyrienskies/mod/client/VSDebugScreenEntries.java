package org.valkyrienskies.mod.client;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.ships.LoadedServerShip;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.EntityDraggingInformation;
import org.valkyrienskies.mod.common.util.IEntityDraggingInformationProvider;

/**
 * The F3 ship lines. Minecraft builds the overlay out of registered entries now.
 */
public final class VSDebugScreenEntries {
    private static final ResourceKey<DebugScreenEntry> SHIP_COUNT = key("ship_count");
    private static final ResourceKey<DebugScreenEntry> DRAGGED_BY = key("dragged_by");
    private static final ResourceKey<DebugScreenEntry> TARGETED_SHIP = key("targeted_ship");
    public static final List<ResourceKey<DebugScreenEntry>> ALL = List.of(SHIP_COUNT, DRAGGED_BY, TARGETED_SHIP);
    private static final DebugGroup SHIPS_GROUP = DebugGroup.Builder.titled("Ships").build();
    private static final DebugGroup TARGETED_SHIP_GROUP = DebugGroup.Builder.titled("Targeted Ship").build();

    private VSDebugScreenEntries() {
    }

    private static ResourceKey<DebugScreenEntry> key(final String path) {
        return ResourceKey.create(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.key(), Identifier.fromNamespaceAndPath("valkyrienskies", path));
    }

    public static void register() {
        Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, SHIP_COUNT, new ShipCount());
        Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, DRAGGED_BY, new DraggedBy());
        Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, TARGETED_SHIP, new TargetedShip());
    }

    private static final class ShipCount implements DebugScreenEntry {
        @Override
        public void display(final DebugScreenDisplayer displayer, final @Nullable Level level,
            final @Nullable LevelChunk clientChunk, final @Nullable LevelChunk serverChunk) {
            if (level instanceof final ServerLevel serverLevel) {
                final var world = VSGameUtilsKt.getShipObjectWorld(serverLevel);
                displayer.addToGroup(SHIPS_GROUP, "Ships Loaded: " + world.getLoadedShips().size() + "/" + world.getAllShips().size());
            }
        }
    }

    private static final class DraggedBy implements DebugScreenEntry {
        @Override
        public void display(final DebugScreenDisplayer displayer, final @Nullable Level level,
            final @Nullable LevelChunk clientChunk, final @Nullable LevelChunk serverChunk) {
            final var player = Minecraft.getInstance().player;
            if (player == null || level == null) {
                return;
            }
            final EntityDraggingInformation info = ((IEntityDraggingInformationProvider) player).getDraggingInformation();
            if (info != null && info.isEntityBeingDraggedByAShip()) {
                final Long shipId = info.getLastShipStoodOn();
                if (shipId != null) {
                    final Ship ship = VSGameUtilsKt.getAllShips(level).getById(shipId);
                    if (ship != null) {
                        displayer.addToGroup(SHIPS_GROUP, "Dragged by: " + ship.getSlug());
                    }
                }
            }
        }
    }

    private static final class TargetedShip implements DebugScreenEntry {
        @Override
        public void display(final DebugScreenDisplayer displayer, final @Nullable Level level,
            final @Nullable LevelChunk clientChunk, final @Nullable LevelChunk serverChunk) {
            final HitResult hitResult = Minecraft.getInstance().hitResult;
            if (level == null || !(hitResult instanceof final BlockHitResult blockHitResult)) {
                return;
            }
            final BlockPos blockPos = blockHitResult.getBlockPos();
            final Ship ship = VSGameUtilsKt.getShipManagingPos(level, blockPos);
            if (ship == null) {
                return;
            }
            final LoadedServerShip lsship =
                level instanceof final ServerLevel serverLevel ? VSGameUtilsKt.getLoadedShipManagingPos(serverLevel, blockPos) : null;
            displayer.addToGroup(TARGETED_SHIP_GROUP, "Name: " + ship.getSlug());
            if (lsship != null) {
                // Info about physical properties is only visible in singleplayer or while hosting an integrated server.
                displayer.addToGroup(TARGETED_SHIP_GROUP, "Static: " + lsship.isStatic());
                displayer.addToGroup(TARGETED_SHIP_GROUP, "Mass: " + lsship.getInertiaData().getMass() + " kg");
            }
            final Vector3dc scale = ship.getTransform().getShipToWorldScaling();
            displayer.addToGroup(TARGETED_SHIP_GROUP, String.format(Locale.ROOT, "Ship Scale: %.3f / %.3f / %.3f", scale.x(), scale.y(), scale.z()));
            final Vector3dc linVel = ship.getVelocity();
            displayer.addToGroup(TARGETED_SHIP_GROUP, String.format(Locale.ROOT, "Linear Velocity: %.3f / %.3f / %.3f, total: %.3f m/s",
                linVel.x(), linVel.y(), linVel.z(), linVel.length()));
            final Vector3dc angVel = ship.getOmega();
            displayer.addToGroup(TARGETED_SHIP_GROUP, String.format(Locale.ROOT, "Angular Velocity: %.3f / %.3f / %.3f", angVel.x(), angVel.y(), angVel.z()));
            final Vec3 pos = VSGameUtilsKt.toWorldCoordinates(ship, Vec3.atCenterOf(blockPos));
            displayer.addToGroup(TARGETED_SHIP_GROUP, String.format(Locale.ROOT, "Targeted World Position: %.3f / %.3f / %.3f", pos.x(), pos.y(), pos.z()));
        }
    }
}
