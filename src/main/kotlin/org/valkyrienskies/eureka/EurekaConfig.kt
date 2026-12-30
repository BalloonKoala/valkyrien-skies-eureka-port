package org.valkyrienskies.eureka

import net.neoforged.neoforge.common.ModConfigSpec
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig
import org.jetbrains.annotations.ApiStatus
import org.valkyrienskies.core.internal.config.ConfigEntry
import org.valkyrienskies.mod.api.config.VSConfigApi
import org.valkyrienskies.mod.common.config.ConfigType
import org.valkyrienskies.mod.common.hooks.VSGameEvents.ConfigUpdateEntry
import java.util.HashMap

object EurekaConfig {

    @JvmStatic
    val forgeConfigValuesMap: HashMap<String, ModConfigSpec.ConfigValue<*>> = HashMap()

    private val configValueConsumer = { name: String, value: ModConfigSpec.ConfigValue<*> ->
        forgeConfigValuesMap[name] = value
    }

    @JvmField
    val CLIENT = Client()

    @JvmField
    val SERVER = Server()

    private val eurekaConfig = VSConfigApi.buildVSConfigModel(SERVER)
    val EUREKA_SPEC: ModConfigSpec = VSConfigApi.buildModConfigSpec(
        configCategory = eurekaConfig.root,
        builder = ModConfigSpec.Builder(),
        forgeConfigValueConsumer = configValueConsumer
    ).build()

    class Client

    class Server {

        @ConfigEntry(description = "Movement power per engine when heated fully")
        var enginePowerLinear: Float = 500000f

        @ConfigEntry(description = "Movement power per engine with minimal heat")
        var enginePowerLinearMin: Float = 10000f



        @ConfigEntry(description = "The amount of heat a engine loses per tick")
        var engineHeatLoss = 0.01f

        @ConfigEntry(description = "The amount of heat a gain per tick (when burning)")
        var engineHeatGain = 0.03f

        @ConfigEntry(description = "Increases heat gained at low heat level, and increased heat decreases when at high heat and not consuming fuel")
        var engineHeatChangeExponent = 0.1f

        @ConfigEntry(description = "Pause fuel consumption and power when block is powered")
        var engineRedstoneBehaviorPause = false

        @ConfigEntry(description = "Number of Balloons a single engine can power. 0 disables the feature")
        var maxBalloonsPerEngine = 0

        @ConfigEntry(description = "Avoids consuming fuel when heat is 100%")
        var engineFuelSaving = false

        @ConfigEntry(description = "Increasing this varue will result in more items being able to converted to fuel")
        var engineMinCapacity = 2000

        @ConfigEntry(description = "Fuel burn time multiplier")
        var engineFuelMultiplier = 2f

        @ConfigEntry(description = "Speed in blocks per second that one fully heated engine adds to a ship that weighs engineReferenceMass, running engines sit at about 80% heat. More engines add more, until the ship nears its top speed")
        var engineSpeedPerEngine = 40.0

        @ConfigEntry(description = "Mass in kg of the ship engineSpeedPerEngine is measured on, about a 25 block ship")
        var engineReferenceMass = 12000.0

        @ConfigEntry(description = "How much a heavier ship slows down each engine. Each engine adds (engineReferenceMass / mass) ^ this. 1 = in proportion to mass, 0 = mass doesn't matter")
        var engineMassExponent = 0.6

        @ConfigEntry(description = "Top speed in blocks per second of any ship. Heavier ships get less out of each engine, so they need more engines to get near it")
        var maxShipSpeed = 100.0

        @ConfigEntry(description = "Fastest the far end of a turning ship moves, in blocks per second. Long ships turn slower, so people near the ends don't get flung around")
        var maxTurnEdgeSpeed = 30.0

        @ConfigEntry(description = "Mass in kg of an Electric Weight that's off, the same as an oak log")
        var electricWeightOffMass = 800.0

        @ConfigEntry(description = "Mass in kg of an Electric Weight that's on, the same as a netherite block")
        var electricWeightOnMass = 89680.0

        @ConfigEntry(description = "Ships with a helm heavier than this many kg (about 2000 blocks) skip Valkyrien Skies' block by block air drag, which costs a lot on big ships. Steering and levelling still slow them down")
        var noBlockDragAboveMass = 1000000.0

        @ConfigEntry(description = "Ships get less steady as they speed up to this many blocks per second, and hold themselves level harder past it, so fast ships don't tip over")
        var stableSpeed = 15.0

        @ConfigEntry(description = "Explosion power of a small cannonball. TNT is 4")
        var smallCannonballPower = 3.0

        @ConfigEntry(description = "Explosion power of a medium cannonball")
        var mediumCannonballPower = 6.0

        @ConfigEntry(description = "Explosion power of a large cannonball")
        var largeCannonballPower = 12.0

        @ConfigEntry(description = "Max reverse speed of a ship with engines")
        var maxReverseSpeedFromEngines = 5.0

        @ConfigEntry(description = "The speed at which the ship stabilizes")
        var stabilizationSpeed = 10.0

        @ConfigEntry(description = "How how much force is Kg each floater supports")
        var floaterBuoyantLift = 2_000.0

        @ConfigEntry(description = "The maximum amount extra each floater will multiply the buoyant force by, irrespective of mass")
        var maxFloaterBuoyantFactor = 0.1

        @ConfigEntry(description = "how much the mass decreases the speed.")
        var speedMassScale = 1.0

        // Sensitivity of the up/down impulse buttons.
        // TODO maybe should be moved to VS2 client-side config?
        @ConfigEntry(description = "Vertical sensitivity when ascending")
        var baseImpulseElevationRate = 2.0

        @ConfigEntry(description = "Vertical sensitivity when descending")
        var baseImpulseDescendRate = 4.0

        @ConfigEntry(description = "The max elevation speed boost gained by having extra extra balloons")
        var balloonElevationMaxSpeed = 5.5

        // Higher numbers make the ship accelerate to max speed faster
        @ConfigEntry(description = "Ascend and descend acceleration")
        var elevationSnappiness = 1.0

        @ConfigEntry(description = "Allows ships without a helm (passive ships) to use floaters and balloons")
        var allowFloatersAndBalloonsOnNonEurekaShips = true

        @ConfigEntry(description = "The height where balloons starts to loose effectiveness on ships without a helm")
        var passiveBalloonMinHeight = 64.0

        @ConfigEntry(description = "The height where balloons effectiveness is zero on ships without a helm")
        var passiveBalloonMaxHeight = 400.0

        // Allow Eureka controlled ships to be affected by fluid drag
        @ConfigEntry(description = "Allow Eureka controlled ships to be affected by fluid drag")
        var doFluidDrag = false

        // Do i need to explain? the mass 1 baloon gets to float
        @ConfigEntry(description = "Amount of mass in kg a balloon can lift")
        var massPerBalloon = 5000.0

        // The amount of speed that the ship can move at when the left/right impulse button is held down.
        @ConfigEntry(description = "Degrees per second one fully heated engine turns a ship that weighs engineReferenceMass. Heavier ships turn less per engine, and a ship with no engine running doesn't turn")
        var turnDegreesPerEngine = 24.0

        @ConfigEntry(description = "Fastest any ship turns, in degrees per second, however many engines it has")
        var maxTurnDegrees = 90.0

        @ConfigEntry(description = "The maximum linear acceleration at any point on the ship when it stops turning")
        var turnAcceleration = 10.0

        @ConfigEntry(
            description = "The maximum distance from center of mass to one end of the ship considered by " +
                "the turn speed. At it's default of 16, it ensures that really large ships will turn at the same " +
                "speed as a ship with a center of mass only 16 blocks away from the farthest point in the ship. " +
                "That way, large ships do not turn painfully slowly"
        )
        var maxSizeForTurnSpeedPenalty = 16.0

        // The strength used when trying to level the ship
        @ConfigEntry(description = "How much torque a ship will apply to try and keep level")
        var stabilizationTorqueConstant = 15.0

        // Max anti-velocity used when trying to stop the ship
        @ConfigEntry(description = "How fast a ship will stop. 1 = fast stop, 0 = slow stop")
        var linearStabilizeMaxAntiVelocity = 1.0

        // Instability scaled with mass and squared speed
        @ConfigEntry(description = "Stronger stabilization with higher mass, less at higher speeds.")
        var scaledInstability = 70.0

        // Unscaled linear instability cased by speed
        @ConfigEntry(description = "Less stabilization at higher speed.")
        var unscaledInstability = 0.1

        @ConfigEntry(description = "How fast a ship will stop and accelerate.")
        var linearMassScaling = 0.0002

        // Must be positive. higher value will case slower acceleration and deceleration.
        @ConfigEntry(description = "Base mass for linear acceleration in Kg.")
        var linearBaseMass = 50.0

        // when value is same as linearMaxMass. actual value will be close to linearMaxMass when 5 times over
        @ConfigEntry(description = "Max mass for the linear stabilisation, will smooth out before reaching max value.")
        var linearMaxMass = 10000.0

        @ConfigEntry(description = "Max unscaled speed in m/s without engines.")
        var linearBaseSpeed = 3.0

        // Anti-velocity mass relevance when stopping the ship
        // Max 10.0 (means no mass irrelevance)
        @ConfigEntry(description = "How much inertia affects Eureka ships. Max 10 = full inertia")
        var antiVelocityMassRelevance = 0.8

        // Chance that if side will pop, its this chance per side
        @ConfigEntry(description = "Chance for popped balloons to pop adjacent balloons, per side")
        var popSideBalloonChance = 0.3

        @ConfigEntry(description = "Whether the ship helm assembles diagonally connected blocks or not")
        var diagonals = true

        @ConfigEntry(description = "Weight of ballast when lowest redstone power")
        var ballastWeight: Double = 10000.0

        @ConfigEntry(description = "Weight of ballast when highest redstone power")
        var ballastNoWeight: Double = 1000.0

        @ConfigEntry(description = "Whether or not disassembly is permitted")
        var allowDisassembly = true

        @ConfigEntry(description = "Maximum number of blocks allowed in a ship. Set to 0 for no limit")
        var maxShipBlocks = 32 * 32 * 32

        @ConfigEntry(description = "Time until disassembling skips aligning and forces disassembling")
        var disassemblingTimeUntilForced = 1000

        @ConfigEntry(description = "How much % of the blocks in ship need to touch water until non flying ships loose engine power.")
        var waterContactRequiredForNonFlyingShipEngine = 0.1
    }
    @ApiStatus.Internal
    fun update(config: ModConfig) {
        val loaded = config.loadedConfig?.config() ?: return
        val updatedEntries = mutableSetOf<ConfigUpdateEntry>()
        with(VSConfigApi) { eurekaConfig.applyToModel({ key: String -> loaded.get<Any?>(key) }, ConfigType.CORE_SERVER, updatedEntries) }
    }
}
