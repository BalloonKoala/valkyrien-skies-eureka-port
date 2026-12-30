package org.valkyrienskies.mod.mixinducks.server.level;

import java.util.Set;
import net.minecraft.server.network.ServerPlayerConnection;

public interface TrackedEntityDuck {
    /** The players this entity is shown to right now. */
    Set<ServerPlayerConnection> vs$getSeenBy();
}
