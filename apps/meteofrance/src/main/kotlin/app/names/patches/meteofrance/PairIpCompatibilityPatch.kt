/*
 * Copyright (C) 2026 PionicLithium
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

/**
 * PairIP's Java-layer licence entry point.
 * Calls out to Play, evaluates the verdict, and triggers the "not licensed" path.
 */
internal object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * PairIP's content provider.  Constructed and started at process init and
 * calls into the licence client before any Activity exists, so it must be
 * neutralised as well.
 */
internal object PairIpLicenseContentProviderFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseContentProvider;",
    name = "onCreate",
    returnType = "Z",
)

private val METEO_FRANCE_COMPATIBILITY = Compatibility(
    packageName = "fr.meteo",
    name = "Météo-France",
    targets = listOf(AppTarget(version = "8.8.0")),
)

@Suppress("unused")
val pairIpCompatibilityPatch = bytecodePatch(
    name = "PairIP Bypass",
    description = "Neutralises the PairIP Java licence gate " +
        "(LicenseClient.checkLicense + LicenseContentProvider.onCreate) so a " +
        "re-signed Météo-France 8.8.0 build passes the Play licence check.",
) {
    compatibleWith(METEO_FRANCE_COMPATIBILITY)

    execute {
        // 1. Make the licence check itself a no-op.
        PairIpCheckLicenseFingerprint.method.addInstructions(
            0,
            "return-void",
        )

        // 2. Prevent the content provider from ever scheduling the check.
        PairIpLicenseContentProviderFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
