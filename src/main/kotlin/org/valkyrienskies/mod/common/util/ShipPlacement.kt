package org.valkyrienskies.mod.common.util

import net.minecraft.client.Minecraft
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import org.valkyrienskies.mod.common.networking.PacketPlayerPlacedOnShip
import org.valkyrienskies.mod.common.shipObjectWorld

/**
 * Client only. Puts the player on their spot on the ship when a teleport was meant for one, using the ship as this client
 * has it right now, so neither the ship's speed nor the player's ping can make them miss the deck.
 */
object ShipPlacement {
    private var placement: PacketPlayerPlacedOnShip? = null
    private var lastTeleport: Vec3? = null

    /** The placement and its teleport may be handled in either order. */
    fun onPlacement(packet: PacketPlayerPlacedOnShip) {
        placement = packet
        if (lastTeleport?.let { belongsTo(packet, it) } == true) place()
    }

    @JvmStatic
    fun onTeleport(to: Vec3) {
        lastTeleport = to
        if (placement?.let { belongsTo(it, to) } == true) place()
    }

    private fun belongsTo(packet: PacketPlayerPlacedOnShip, teleport: Vec3) =
        packet.worldX == teleport.x && packet.worldY == teleport.y && packet.worldZ == teleport.z

    private fun place() {
        val packet = placement ?: return
        placement = null
        lastTeleport = null
        val player = Minecraft.getInstance().player ?: return
        if (player.isPassenger) return
        val ship = player.level().shipObjectWorld.allShips.getById(packet.shipID) ?: return
        val pos = ship.transform.shipToWorld.transformPosition(Vector3d(packet.x, packet.y, packet.z)).toMinecraft()
        player.setPos(pos)
        player.setOldPosAndRot(pos, player.yRot, player.xRot)
        // Carried along from the first tick, not from when their feet touch the deck
        (player as IEntityDraggingInformationProvider).`vs$dragImmediately`(ship)
    }
}
