package app.names.patches.meteofrance.pairip

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.deleteResource

internal val PairipResourcesPatch = patch(
    name = "PairIP Resources",
    description = "Removes the embedded PairIP VM bytecode asset " +
        "(assets/DJLXwDh8CFXk5Mgh).",
) {
    execute {
        // The global deleteResource() replaces the deprecated delete().
        deleteResource("assets/DJLXwDh8CFXk5Mgh")
    }
}
