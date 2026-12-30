package app.template.patches.avplay

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Mixpanel, Firebase Analytics, Crashlytics and related automatic telemetry components.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "AvPlay",
            packageName = "com.av.playground",
            apkFileType = ApkFileType.APK,
            targets = listOf(AppTarget(version = "2.3.4")),
        )
    )

    execute {
        val mixpanelInit = MixpanelInitFingerprint.match()
        mixpanelInit.method.removeInstructions(
            mixpanelInit.instructionMatches[0].index,
            2,
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            val disabledComponents = setOf(
                "com.google.firebase.provider.FirebaseInitProvider",
                "com.google.firebase.components.ComponentDiscoveryService",
                "com.google.android.gms.measurement.AppMeasurementReceiver",
                "com.google.android.gms.measurement.AppMeasurementService",
                "com.google.android.gms.measurement.AppMeasurementJobService",
                "com.google.firebase.sessions.SessionLifecycleService",
                "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            )

            listOf("provider", "service", "receiver").forEach { tag ->
                manifest.elements(tag).forEach { component ->
                    if (component.attribute("android:name") in disabledComponents) {
                        component.setAttribute("android:enabled", "false")
                    }
                }
            }

            val application = manifest.elements("application").first()
            setMetaData(application, "firebase_analytics_collection_enabled", "false")
            setMetaData(application, "firebase_crashlytics_collection_enabled", "false")

            val trackingPermissions = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
            )
            manifest.elements("uses-permission").forEach { permission ->
                if (permission.attribute("android:name") in trackingPermissions) {
                    permission.remove()
                }
            }
        }
    }
}

private fun setMetaData(
    application: app.morphe.patcher.xml.XmlElement,
    name: String,
    value: String,
) {
    val existing = application.elements("meta-data")
        .firstOrNull { it.attribute("android:name") == name }
    if (existing != null) {
        existing.setAttribute("android:value", value)
    } else {
        application.appendChild("meta-data") {
            setAttribute("android:name", name)
            setAttribute("android:value", value)
        }
    }
}

object MixpanelInitFingerprint : Fingerprint(
    definingClass = "Lcom/av/playground/MainApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("7bc88f58f14c93788c959d0aeca4cdb8"),
        methodCall(
            definingClass = "Lcom/mixpanel/android/mpmetrics/MixpanelAPI;",
            name = "getInstance",
            parameters = listOf(
                "Landroid/content/Context;",
                "Ljava/lang/String;",
                "Z",
            ),
            returnType = "Lcom/mixpanel/android/mpmetrics/MixpanelAPI;",
        ),
    ),
)
