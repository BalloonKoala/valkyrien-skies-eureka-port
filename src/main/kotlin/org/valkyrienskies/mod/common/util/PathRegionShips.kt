package org.valkyrienskies.mod.common.util

import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.pathfinder.PathType
import org.joml.Vector3d
import org.joml.primitives.AABBd
import org.valkyrienskies.core.api.ships.Ship
import org.valkyrienskies.mod.common.config.VSGameConfig
import org.valkyrienskies.mod.common.getShipsIntersecting
import org.valkyrienskies.mod.mixin.feature.ai.node_evaluator.WalkNodeEvaluatorInvoker

/**
 * The ships a mob may come across while it looks for a path. Found once per search: a search looks at hundreds or
 * thousands of blocks, and nearly all of them happen with no ship around at all.
 */
class PathRegionShips(private val level: Level, minX: Double, minZ: Double, maxX: Double, maxZ: Double) {
    private val ships: List<Ship> =
        if (!VSGameConfig.SERVER.aiOnShips) emptyList()
        else level.getShipsIntersecting(AABBd(minX, -ANY_HEIGHT, minZ, maxX, ANY_HEIGHT, maxZ)).toList()

    private val pos = Vector3d()
    private val blockPos = BlockPos.MutableBlockPos()
    private var chunk: LevelChunk? = null
    private var chunkX = Int.MIN_VALUE
    private var chunkZ = Int.MIN_VALUE

    /** What's at this block for a mob, with [inWorld] being what the world has there. */
    fun pathType(x: Int, y: Int, z: Int, inWorld: PathType): PathType {
        // Solid ground stays solid, whatever ship is parked over it
        if (ships.isEmpty() || inWorld == PathType.BLOCKED) return inWorld
        val midX = x + 0.5
        val midY = y + 0.5
        val midZ = z + 0.5
        var result = inWorld
        for (i in ships.indices) {
            val ship = ships[i]
            val box = ship.worldAABB
            if (midX < box.minX() || midX > box.maxX() || midZ < box.minZ() || midZ > box.maxZ() ||
                midY < box.minY() || midY > box.maxY()
            ) continue
            // The middle of the block, its corner lies right between blocks of a ship that isn't turned
            ship.worldToShip.transformPosition(midX, midY, midZ, pos)
            val shipX = Mth.floor(pos.x)
            val shipY = Mth.floor(pos.y)
            val shipZ = Mth.floor(pos.z)
            val chunk = chunkAt(shipX shr 4, shipZ shr 4) ?: continue
            val onShip = WalkNodeEvaluatorInvoker.callGetPathTypeFromState(chunk, blockPos.set(shipX, shipY, shipZ))
            when {
                onShip === PathType.BLOCKED -> return onShip
                onShip !== PathType.OPEN -> result = onShip
                // The inside of a hull below the waterline is dry
                inWorld === PathType.WATER && result === PathType.WATER -> result = PathType.OPEN
            }
        }
        return result
    }

    // Only chunks that are there already, a mob looking around shouldn't make the server load a ship
    private fun chunkAt(x: Int, z: Int): LevelChunk? {
        if (x != chunkX || z != chunkZ) {
            chunk = level.chunkSource.getChunkNow(x, z)
            chunkX = x
            chunkZ = z
        }
        return chunk
    }

    private companion object {
        const val ANY_HEIGHT = 1e6
    }
}

/** A region of the world made for one path search, with the ships in it. */
interface PathRegionShipsProvider {
    val pathShips: PathRegionShips
}
