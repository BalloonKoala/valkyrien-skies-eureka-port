package org.valkyrienskies.mod.client

import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

/** Since 26.4 renderers and screens are registered under the same name as the thing they belong to. */
object ClientRegistration {
    @JvmStatic
    fun <T : Entity> entityRenderer(type: EntityType<out T>, renderer: EntityRendererProvider<T>) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getResourceKey(type).orElseThrow().identifier(), renderer)
    }

    @JvmStatic
    fun <T : BlockEntity, S : BlockEntityRenderState> blockEntityRenderer(
        type: BlockEntityType<out T>, renderer: BlockEntityRendererProvider<T, S>
    ) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getResourceKey(type).orElseThrow().identifier(), renderer)
    }

    @JvmStatic
    fun <M : AbstractContainerMenu, U> menuScreen(type: MenuType<M>, screen: MenuScreens.ScreenConstructor<M, U>)
        where U : Screen, U : MenuAccess<M> {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getResourceKey(type).orElseThrow().identifier(), screen)
    }
}
