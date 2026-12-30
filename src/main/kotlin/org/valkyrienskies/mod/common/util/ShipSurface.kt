package org.valkyrienskies.mod.common.util

import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import org.joml.Vector3d
import org.joml.primitives.AABBd
import org.valkyrienskies.core.api.ships.Ship
import org.valkyrienskies.mod.common.config.VSGameConfig
import org.valkyrienskies.mod.common.getShipsIntersecting
import org.valkyrienskies.mod.common.isShipNear

/**
 * Where a walking mob told to go to a spot really has to go. The game moves the spot down to the first block below it,
 * or up out of the ground, but only looks at the world. On a deck that's the ground or the seabed below the ship.
 */
object ShipSurface {
    /** The spot on a ship to go to for [pos], or null if the world has something there first or no ship is around. */
    @JvmStatic
    fun find(level: Level, pos: BlockPos): BlockPos? {
        if (!VSGameConfig.SERVER.aiOnShips) return null
        val x = pos.x + 0.5
        val z = pos.z + 0.5
        val minY = level.minY.toDouble()
        if (!level.shipColumnNear(x, z, minY, pos.y + 1.0)) return null
        val ships = level.getShipsIntersecting(AABBd(x, minY, z, x, pos.y + 1.0, z)).toList()
        if (ships.isEmpty()) return null

        val at = BlockPos.MutableBlockPos()
        val temp = Vector3d()
        fun onShip(y: Int): BlockState? {
            for (ship in ships) {
                val state = stateAt(level, ship, x, y + 0.5, z, temp, at) ?: continue
                if (!state.isAir) return state
            }
            return null
        }

        var y = pos.y
        val here = onShip(y)
        if (here != null) {
            // Inside of the ship, so on top of what's there
            if (!here.isSolid) return pos
            while (y < level.maxY && onShip(y)?.isSolid == true) y++
            return BlockPos(pos.x, y, pos.z)
        }
        val lowest = maxOf(level.minY, Mth.floor(ships.minOf { it.worldAABB.minY() }))
        val world = BlockPos.MutableBlockPos(pos.x, y, pos.z)
        while (y >= lowest) {
            // Ground above the ship, the game finds that by itself
            if (!level.getBlockState(world.setY(y)).isAir) return null
            if (onShip(y) != null) return BlockPos(pos.x, y + 1, pos.z)
            y--
        }
        return null
    }

    private fun Level.shipColumnNear(x: Double, z: Double, minY: Double, maxY: Double) =
        isShipNear(net.minecraft.world.phys.AABB(x, minY, z, x, maxY, z))

    private fun stateAt(
        level: Level, ship: Ship, x: Double, y: Double, z: Double, temp: Vector3d, at: BlockPos.MutableBlockPos
    ): BlockState? {
        ship.worldToShip.transformPosition(x, y, z, temp)
        at.set(Mth.floor(temp.x), Mth.floor(temp.y), Mth.floor(temp.z))
        return level.chunkSource.getChunkNow(at.x shr 4, at.z shr 4)?.getBlockState(at)
    }
}
