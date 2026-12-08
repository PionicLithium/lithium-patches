
    
  
package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

/**
 * PairIP's Java licence entry point used by Météo-France 8.8.0.
 *
 * This is a Java-layer-only patch. It does not modify libpairipcore.so and
 * does not claim to resolve a separate native integrity/virtual-machine failure.
 */
private object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val METEO_FRANCE_COMPATIBILITY = Compatibility(
    packageName = "fr.meteo",
    name = "Météo-France",
    targets = listOf(AppTarget(version = "8.8.0")),
)

@Suppress("unused")
val pairIpCompatibilityPatch = bytecodePatch(
    name = "PairIP Compatibility",
    description = "Météo-France 8.8.0 Java-layer PairIP compatibility patch.",
) {
    compatibleWith(METEO_FRANCE_COMPATIBILITY)

    execute {
        PairIpCheckLicenseFingerprint.method.addInstructions(
            0,
            "return-void",
        )
    }
}
