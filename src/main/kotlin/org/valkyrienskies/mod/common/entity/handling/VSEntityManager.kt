package org.valkyrienskies.mod.common.entity.handling

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.networking.PacketSyncVSEntityTypes
import org.valkyrienskies.mod.common.util.MinecraftPlayer
import org.valkyrienskies.mod.common.vsCore
import java.util.concurrent.ConcurrentHashMap
import kotlin.text.RegexOption.IGNORE_CASE

// TODO if needed initialize the handler with certain settings
object VSEntityManager {
    private val entityHandlersNamed = HashMap<Identifier, VSEntityHandler>()
    private val namedEntityHandlers = HashMap<VSEntityHandler, Identifier>()
    private val entityHandlers = HashMap<EntityType<*>, VSEntityHandler>()
    private val default = WorldEntityHandler
    private var contraptionHandler: VSEntityHandler = DefaultShipyardEntityHandler

    // The handler of every entity type seen so far. Asked many times a tick for every entity, from more than one thread
    private val handlers = ConcurrentHashMap<EntityType<*>, VSEntityHandler>()

    init {
        register(Identifier.fromNamespaceAndPath(ValkyrienSkiesMod.MOD_ID, "shipyard"), DefaultShipyardEntityHandler)
        register(Identifier.fromNamespaceAndPath(ValkyrienSkiesMod.MOD_ID, "default"), WorldEntityHandler)
    }

    /**
     * Register the handler with a name
     *
     * @param name The name of the entity handler
     * @param entityHandler The entity handler
     */
    fun register(name: Identifier, entityHandler: VSEntityHandler) {
        entityHandlersNamed[name] = entityHandler
        namedEntityHandlers[entityHandler] = name
    }

    fun registerContraptionHandler(contraptionHandler: VSEntityHandler) {
        this.contraptionHandler = contraptionHandler
    }

    /**
     * Pair the entity type with the entity handler
     * Should be preferably configured via datapacks
     *
     * @param entityType The entity type
     * @param entityHandler The entity handler
     */
    fun pair(entityType: EntityType<*>, entityHandler: VSEntityHandler) {
        entityHandlers[entityType] = entityHandler
        handlers.remove(entityType)
    }

    fun getHandler(entity: Entity): VSEntityHandler {
        return handlers[entity.type] ?: findHandler(entity)
    }

    private fun findHandler(entity: Entity): VSEntityHandler {
        val handler = entityHandlers[entity.type] ?: determineDefaultHandler(entity)
        handlers[entity.type] = handler
        return handler
    }

    private val seatRegistryName = "(?<![a-z])(seat|chair)(?![a-z])".toRegex(IGNORE_CASE)

    // Uses some heuristics to try to figure out which VSEntityHandler we should use for an entity
    private fun determineDefaultHandler(entity: Entity): VSEntityHandler {
        try {
            val className = entity::class.java.simpleName
            val registryName = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)

            if (entity is Projectile || className.contains("SeatEntity", true) || registryName.path.contains(seatRegistryName)) {
                return DefaultShipyardEntityHandler
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        return default
    }

    fun getHandler(type: Identifier): VSEntityHandler? {
        return entityHandlersNamed[type]
    }

    // Sends a packet with all the entity -> handler pairs to the client
    fun syncHandlers(player: MinecraftPlayer) {
        val entityTypes: Map<Int, String> =
            (0 until BuiltInRegistries.ENTITY_TYPE.count())
                .asSequence()
                .mapNotNull { i ->
                    val handler = entityHandlers[BuiltInRegistries.ENTITY_TYPE.byId(i)] ?: return@mapNotNull null
                    i to namedEntityHandlers[handler].toString()
                }
                .toMap()

        with(vsCore.simplePacketNetworking) {
            PacketSyncVSEntityTypes(entityTypes).sendToClient(player)
        }
    }

    @JvmStatic
    fun isShipyardEntity(entity: Entity): Boolean {
        return getHandler(entity) == DefaultShipyardEntityHandler
    }
}
