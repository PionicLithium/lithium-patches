/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Unofficial community patch. Not affiliated with Météo-France or MorpheApp.
 */
package app.names.patches.meteofrance

import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction

/**
 * Display entry points used by the Google Mobile Ads SDK for full-screen ads.
 * These are deliberately narrow: banner and native ad view APIs are not touched.
 *
 * Interstitial show() calls are included as a fallback for apps that implement a
 * launch takeover with an interstitial rather than AppOpenAd. That also means
 * in-app interstitial placements using these APIs will be skipped.
 */
private val fullScreenAdShowCalls = listOf(
    // Google Mobile Ads App Open ad (the SDK's dedicated app-launch format).
    methodCall(
        definingClass = "Lcom/google/android/gms/ads/appopen/AppOpenAd;",
        name = "show",
        parameters = listOf("Landroid/app/Activity;"),
        returnType = "V",
    ),
    // Current Google Mobile Ads interstitial API.
    methodCall(
        definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
        name = "show",
        parameters = listOf("Landroid/app/Activity;"),
        returnType = "V",
    ),
    // Current Google Ad Manager interstitial API.
    methodCall(
        definingClass = "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;",
        name = "show",
        parameters = listOf("Landroid/app/Activity;"),
        returnType = "V",
    ),
    // Legacy Google Mobile Ads SDK interstitial API.
    methodCall(
        definingClass = "Lcom/google/android/gms/ads/InterstitialAd;",
        name = "show",
        parameters = emptyList(),
        returnType = "V",
    ),
    // Legacy Google Ad Manager interstitial API.
    methodCall(
        definingClass = "Lcom/google/android/gms/ads/AdManagerInterstitialAd;",
        name = "show",
        parameters = emptyList(),
        returnType = "V",
    ),
)

@Suppress("unused")
val skipMeteoFranceStartupAdsPatch = patch(
    name = "Skip startup full-screen ads",
    description = "Skips Google Mobile Ads app-open/interstitial displays. Banner and native ad views are left unchanged; interstitials elsewhere may also be skipped.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Météo-France",
            packageName = "fr.meteo",
            targets = listOf(AppTarget(version = "8.8.0")),
        ),
    )

    execute {
        var patchedCallCount = 0

        fullScreenAdShowCalls.forEach { filter ->
            // Replace the void show() invoke with a NOP. The call has no return
            // value, so this preserves register state and surrounding control flow.
            filter.matchAllMethodIndicesForEach { index ->
                replaceInstruction(index, "nop")
                patchedCallCount++
            }
        }

        // Fail closed rather than silently produce an unchanged APK when the
        // app's ad SDK/call path differs from the fingerprints above.
        check(patchedCallCount > 0) {
            "No supported Google Mobile Ads full-screen show() call was found in fr.meteo. This app build needs a new APK-specific fingerprint."
        }
    }
}
