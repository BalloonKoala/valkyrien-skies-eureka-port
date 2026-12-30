package org.valkyrienskies.mod.common.config

import org.valkyrienskies.core.api.ships.ClientShip

enum class ShipRenderer {
    VANILLA,
    FLYWHEEL
}

val ClientShip.shipRenderer: ShipRenderer
    // Asked for every section of every ship every frame. Ships have no setting of their own for it yet
    get() = VSGameConfig.CLIENT.defaultRenderer
