package org.valkyrienskies.eureka

import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.Level
import org.valkyrienskies.eureka.entity.Cannonball
import org.valkyrienskies.eureka.registry.DeferredRegister
import org.valkyrienskies.eureka.registry.RegistrySupplier
import org.valkyrienskies.mod.client.ClientRegistration

private typealias EFactory<T> = (EntityType<T>, Level) -> T
private typealias RFactory<T> = EntityRendererProvider<T>

private data class ToRegEntityRenderer<T : Entity>(
    val type: RegistrySupplier<EntityType<T>>,
    val renderer: RFactory<in T>
) {
    fun register() =
        ClientRegistration.entityRenderer(type.get(), renderer)
}

object EurekaEntities {
    private val ENTITIES = DeferredRegister.create(EurekaMod.MOD_ID, Registries.ENTITY_TYPE)
    private val ENTITY_RENDERERS = mutableListOf<ToRegEntityRenderer<*>>()

    // val SEAT = ::SeatEntity category MobCategory.MISC byName "seat" registerRenderer ::EmptyRenderer

    val CANNONBALL = EntityType.Builder.of({ type: EntityType<Cannonball>, level: Level -> Cannonball(type, level) }, MobCategory.MISC)
        .sized(0.5f, 0.5f).clientTrackingRange(10).updateInterval(2)
        .byName("cannonball")

    fun register() {
        ENTITIES.applyAll()
    }

    private infix fun <T : Entity> EFactory<T>.category(category: MobCategory) =
        EntityType.Builder.of(this, category)

    private infix fun <T : Entity> EntityType.Builder<T>.configure(run: EntityType.Builder<T>.() -> Unit) =
        this.apply { run(this) }

    private infix fun <T : Entity> RegistrySupplier<EntityType<T>>.registerRenderer(factory: RFactory<in T>) =
        this.apply { ENTITY_RENDERERS += ToRegEntityRenderer(this, factory) }

    private infix fun <T : Entity> EntityType.Builder<T>.byName(name: String) =
        ENTITIES.register(name) { this.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(EurekaMod.MOD_ID, name))) }

    @JvmStatic
    fun registerRenderers() =
        ENTITY_RENDERERS.forEach { it.register() }
}
