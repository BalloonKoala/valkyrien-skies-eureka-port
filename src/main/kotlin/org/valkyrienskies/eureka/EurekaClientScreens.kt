package org.valkyrienskies.eureka

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import org.valkyrienskies.eureka.EurekaScreens.DETACHER
import org.valkyrienskies.eureka.EurekaScreens.ENGINE
import org.valkyrienskies.eureka.gui.detacher.DetacherScreen
import org.valkyrienskies.eureka.EurekaScreens.SHIP_HELM
import org.valkyrienskies.eureka.gui.engine.EngineScreen
import org.valkyrienskies.eureka.gui.shiphelm.ShipHelmScreen
import org.valkyrienskies.eureka.registry.RegistrySupplier
import org.valkyrienskies.mod.client.ClientRegistration

private typealias SFactory<T> = (handler: T, playerInv: Inventory, text: Component) -> AbstractContainerScreen<T>

private data class ClientScreenRegistar<T : AbstractContainerMenu>(
    val type: RegistrySupplier<MenuType<T>>,
    val factory: SFactory<T>
) {
    fun register() = ClientRegistration.menuScreen(type.get(), factory)
}

object EurekaClientScreens {
    private val SCREENS_CLIENT = mutableListOf<ClientScreenRegistar<*>>()

    init {
        SHIP_HELM withScreen ::ShipHelmScreen
        ENGINE withScreen ::EngineScreen
        DETACHER withScreen ::DetacherScreen
    }

    fun register() {
        SCREENS_CLIENT.forEach { it.register() }
    }

    private infix fun <T : AbstractContainerMenu> RegistrySupplier<MenuType<T>>.withScreen(screen: SFactory<T>) =
        SCREENS_CLIENT.add(ClientScreenRegistar(this, screen))
}
