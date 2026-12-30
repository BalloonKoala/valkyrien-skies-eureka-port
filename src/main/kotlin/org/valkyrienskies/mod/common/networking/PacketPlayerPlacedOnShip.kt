package org.valkyrienskies.mod.common.networking

import org.valkyrienskies.core.impl.networking.simple.SimplePacket

/**
 * Comes along with the teleport that puts a player next to the seat they got off of. The teleport can only say where that
 * is in the world, and on a moving ship that spot is already somewhere else when it arrives. This says where it is on the
 * ship. The world position is the one in the teleport, to tell which teleport this belongs to.
 */
data class PacketPlayerPlacedOnShip(
    val worldX: Double, val worldY: Double, val worldZ: Double,
    val shipID: Long, val x: Double, val y: Double, val z: Double
) : SimplePacket
