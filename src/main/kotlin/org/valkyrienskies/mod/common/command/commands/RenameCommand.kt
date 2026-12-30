package org.valkyrienskies.mod.common.command.commands

import org.valkyrienskies.mod.util.vsPermission
import net.minecraft.commands.arguments.StringArgument
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import org.valkyrienskies.core.api.ships.ServerShip
import org.valkyrienskies.mod.common.command.arguments.ShipArgument
import org.valkyrienskies.mod.common.config.VSGameConfig
import org.valkyrienskies.mod.common.vsCore

object RenameCommand {
    fun register(vs: LiteralArgumentBuilder<CommandSourceStack>) {
        vs.then(literal("rename")
            .requires(vsPermission { VSGameConfig.SERVER.Commands.renameShipCommandPerms })
            .then(argument("ship", ShipArgument.ships())
                .then(argument("newName", StringArgument.string())
                    .executes {
                        vsCore.renameShip(
                            ShipArgument.getShip(it, "ship") as ServerShip,
                            StringArgument.getString(it, "newName")
                        )
                        1
                    }
                )
            )
        )
    }
}
