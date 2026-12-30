package org.valkyrienskies.mod.client.render

import org.joml.Matrix4dc
import org.joml.Vector3d
import kotlin.math.abs

/**
 * The box around a chunk section of a ship, in the world. Every section of a ship is turned the same way, so how big
 * the box gets is worked out once per ship and only the middle moves. Runs for every section of every ship every frame.
 */
class ShipSectionBox {
    private var toWorld: Matrix4dc? = null
    private val middle = Vector3d()

    var halfX = 0.0
        private set
    var halfY = 0.0
        private set
    var halfZ = 0.0
        private set
    val x get() = middle.x
    val y get() = middle.y
    val z get() = middle.z

    fun startShip(shipToWorld: Matrix4dc) {
        toWorld = shipToWorld
        halfX = HALF_SIZE * (abs(shipToWorld.m00()) + abs(shipToWorld.m10()) + abs(shipToWorld.m20()))
        halfY = HALF_SIZE * (abs(shipToWorld.m01()) + abs(shipToWorld.m11()) + abs(shipToWorld.m21()))
        halfZ = HALF_SIZE * (abs(shipToWorld.m02()) + abs(shipToWorld.m12()) + abs(shipToWorld.m22()))
    }

    fun moveTo(sectionX: Int, sectionY: Int, sectionZ: Int) {
        toWorld!!.transformPosition(sectionX * 16.0 + 8.0, sectionY * 16.0 + 8.0, sectionZ * 16.0 + 8.0, middle)
    }

    private companion object {
        // Blocks may stick out of their section a little
        const val HALF_SIZE = 8.6
    }
}
