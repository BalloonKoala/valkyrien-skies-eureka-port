package org.valkyrienskies.mod.common.command

import net.minecraft.commands.suggestions.SuggestionContext
import org.valkyrienskies.mod.common.command.arguments.ShipArgumentParser

@Deprecated(
    replaceWith = ReplaceWith("ShipArgumentParser", "org.valkyrienskies.mod.common.command.arguments.ShipArgumentParser"),
    message = "Moved to arguments package",
    level = DeprecationLevel.ERROR
)
class ShipArgumentParser(source: SuggestionContext?, selectorOnly: Boolean): ShipArgumentParser(source, selectorOnly)
