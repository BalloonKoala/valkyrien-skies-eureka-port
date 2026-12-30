package org.valkyrienskies.mod.common.util

import net.minecraft.server.level.ServerLevel
import org.joml.Vector3dc
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.mod.common.dimensionId
import org.valkyrienskies.mod.common.shipObjectWorld

object DragInfoReporter {
    val shipDragValues = HashMap<ShipId, Vector3dc>()
    val shipLiftValues = HashMap<ShipId, Vector3dc>()

    fun tick(level: ServerLevel) {
        val ships = level.shipObjectWorld.loadedShips
        val dimension = level.dimensionId
        for (ship in ships) {
            if (ship.chunkClaimDimension != dimension) continue
            val drag = ship.dragController ?: continue
            shipDragValues[ship.id] = drag.getDragForce()
            shipLiftValues[ship.id] = drag.getLiftForce()
        }
        if (shipDragValues.size > ships.size) {
            shipDragValues.keys.removeIf { ships.getById(it) == null }
            shipLiftValues.keys.removeIf { ships.getById(it) == null }
        }
    }
}
