package org.valkyrienskies.mod.common.util

import net.minecraft.core.SectionPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import org.joml.primitives.AABBd
import org.joml.primitives.AABBdc
import org.valkyrienskies.core.api.ships.Ship
import org.valkyrienskies.mod.common.allShips
import org.valkyrienskies.mod.common.config.AddedFeatures
import org.valkyrienskies.mod.common.dimensionId
import org.valkyrienskies.mod.common.shipObjectWorld

/**
 * Finds the ships at a spot. VS core goes through every ship of every dimension for each question and makes a new list
 * each time, and mobs alone ask thousands of times a tick. This keeps the boxes of one dimension's ships together in
 * an array, remade after ships moved, so the answer for the usual case, no ship near, costs next to nothing.
 *
 * Ships only move at the start and the end of a tick, see [shipsMoved]. The boxes here are a bit bigger than the ships
 * are, and a ship found with them is checked against where it is right now, so the answers match core's.
 *
 * Only for the level's own thread. Other threads get core's search.
 */
class ShipLookup(private val level: Level) {
    private val isClient = level !is ServerLevel
    private var ships = arrayOfNulls<Ship>(8)
    private var boxes = DoubleArray(8 * 6)
    private var count = 0
    private var madeAt = -1
    private var madeFrom: Any? = null
    private var madeSize = -1

    // The boxes around all chunks of each ship, see [anyAroundChunks]. Only made when asked for
    private var chunkBoxes = DoubleArray(0)
    private var hasChunkBoxes = false

    /** False when certainly no ship touches this box. */
    fun isNear(minX: Double, minY: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double): Boolean {
        if (!isUpToDate()) return !level.allShips.isEmpty()
        for (i in 0 until count) {
            if (touches(boxes, i * 6, minX, minY, minZ, maxX, maxY, maxZ)) return true
        }
        return false
    }

    /** The ships whose box touches [box], what core's `getIntersecting` gives. */
    fun intersecting(box: AABBdc): Iterable<Ship> {
        if (!isUpToDate()) return level.allShips.getIntersecting(box, level.dimensionId)
        var found: ArrayList<Ship>? = null
        for (i in 0 until count) {
            if (!touches(boxes, i * 6, box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) continue
            val ship = ships[i]!!
            val now = ship.worldAABB
            if (now.maxX() >= box.minX() && now.maxY() >= box.minY() && now.maxZ() >= box.minZ() &&
                now.minX() <= box.maxX() && now.minY() <= box.maxY() && now.minZ() <= box.maxZ() &&
                ship.chunkClaimDimension == level.dimensionId
            ) {
                (found ?: ArrayList<Ship>(2).also { found = it }).add(ship)
            }
        }
        return found ?: emptyList()
    }

    /**
     * Whether [test] is true for any ship with [box] in or around its chunks. A ship that was just loaded can have a
     * box that's still too small, its chunks are always known.
     */
    inline fun anyAroundChunks(box: AABB, test: (Ship) -> Boolean): Boolean {
        for (ship in aroundChunks(box)) if (test(ship)) return true
        return false
    }

    fun aroundChunks(box: AABB): List<Ship> {
        if (!isUpToDate()) {
            val temp = AABBd()
            return level.allShips.filter { ship ->
                ship.chunkClaimDimension == level.dimensionId && chunkBox(ship, temp) && temp.intersectsAABB(box.toJOML())
            }
        }
        if (!hasChunkBoxes) makeChunkBoxes()
        var found: ArrayList<Ship>? = null
        for (i in 0 until count) {
            if (touches(chunkBoxes, i * 6, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ)) {
                (found ?: ArrayList<Ship>(2).also { found = it }).add(ships[i]!!)
            }
        }
        return found ?: emptyList()
    }

    private fun touches(
        from: DoubleArray, at: Int, minX: Double, minY: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double
    ) = from[at + 3] >= minX && from[at] <= maxX && from[at + 5] >= minZ && from[at + 2] <= maxZ &&
        from[at + 4] >= minY && from[at + 1] <= maxY

    private fun isUpToDate(): Boolean {
        val owner = if (level is ServerLevel) level.server.runningThread else AddedFeatures.clientThread
        if (Thread.currentThread() !== owner) return false
        val world = level.shipObjectWorld
        val moves = if (isClient) clientMoves else serverMoves
        if (madeAt != moves || madeFrom !== world || madeSize != world.allShips.size) {
            remake(world.allShips)
            madeAt = moves
            madeFrom = world
            madeSize = world.allShips.size
        }
        return true
    }

    private fun remake(all: Iterable<Ship>) {
        val dimension = level.dimensionId
        val before = count
        count = 0
        hasChunkBoxes = false
        for (ship in all) {
            if (ship.chunkClaimDimension != dimension) continue
            if (count == ships.size) {
                ships = ships.copyOf(count * 2)
                boxes = boxes.copyOf(count * 12)
            }
            val box = ship.worldAABB
            val at = count * 6
            boxes[at] = box.minX() - MARGIN
            boxes[at + 1] = box.minY() - MARGIN
            boxes[at + 2] = box.minZ() - MARGIN
            boxes[at + 3] = box.maxX() + MARGIN
            boxes[at + 4] = box.maxY() + MARGIN
            boxes[at + 5] = box.maxZ() + MARGIN
            ships[count++] = ship
        }
        // Don't hold on to ships that are gone
        for (i in count until before) ships[i] = null
    }

    private fun makeChunkBoxes() {
        if (chunkBoxes.size < boxes.size) chunkBoxes = DoubleArray(boxes.size)
        val box = AABBd()
        for (i in 0 until count) {
            val at = i * 6
            if (chunkBox(ships[i]!!, box)) {
                chunkBoxes[at] = box.minX
                chunkBoxes[at + 1] = box.minY
                chunkBoxes[at + 2] = box.minZ
                chunkBoxes[at + 3] = box.maxX
                chunkBoxes[at + 4] = box.maxY
                chunkBoxes[at + 5] = box.maxZ
            } else {
                // No chunks at all, nothing touches this
                chunkBoxes.fill(Double.NaN, at, at + 6)
            }
        }
        hasChunkBoxes = true
    }

    companion object {
        private const val MARGIN = 8.0

        // The server's and the client's ships move at different times, in singleplayer both are in this program
        @Volatile
        private var serverMoves = 0
        private var clientMoves = 0

        /** To be called on the game's or the server's own thread after its ships moved, appeared or changed size. */
        @JvmStatic
        fun shipsMoved(client: Boolean) {
            if (client) clientMoves++ else serverMoves++
        }

        /** Puts the box around all chunks of [ship], in the world, into [dest]. False if it has none. */
        private fun chunkBox(ship: Ship, dest: AABBd): Boolean {
            var minX = Int.MAX_VALUE
            var minZ = Int.MAX_VALUE
            var maxX = Int.MIN_VALUE
            var maxZ = Int.MIN_VALUE
            ship.activeChunksSet.forEach { x, z ->
                minX = minOf(minX, x)
                minZ = minOf(minZ, z)
                maxX = maxOf(maxX, x)
                maxZ = maxOf(maxZ, z)
            }
            if (minX > maxX) return false
            // How tall the ship is isn't known from its chunks, so that comes from its own box with some room to spare
            val shipBox = ship.shipAABB
            val minY = (shipBox?.minY() ?: Mth.floor(ship.transform.position.y())) - 16
            val maxY = (shipBox?.maxY() ?: Mth.ceil(ship.transform.position.y())) + 16
            dest.setMin(SectionPos.sectionToBlockCoord(minX).toDouble(), minY.toDouble(), SectionPos.sectionToBlockCoord(minZ).toDouble())
            dest.setMax(SectionPos.sectionToBlockCoord(maxX, 15).toDouble(), maxY.toDouble(), SectionPos.sectionToBlockCoord(maxZ, 15).toDouble())
            dest.transform(ship.shipToWorld)
            return true
        }
    }
}

/** Every [Level] has its own [ShipLookup]. */
interface ShipLookupProvider {
    val shipLookup: ShipLookup
}
