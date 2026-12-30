package app.template.patches.avplay

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Disables all locally configurable ad placements. Does not remove server-controlled ad streams.",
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
        AdDataListFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """
        )
    }
}

object AdDataListFingerprint : Fingerprint(
    definingClass = "Lcom/javrocket/playground/model/ConfigKt;",
    name = "getAdDataList",
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "Lcom/javrocket/playground/model/Config;",
        "Lkotlin/jvm/functions/Function1;",
    ),
    filters = listOf(
        string("<this>"),
        string("filterPlacement"),
        methodCall(
            definingClass = "Lcom/javrocket/playground/model/Config;",
            name = "getAds",
            returnType = "Lcom/javrocket/playground/model/Ads;",
        ),
        methodCall(
            definingClass = "Lcom/javrocket/playground/model/Ads;",
            name = "getPlacements",
            returnType = "Lcom/javrocket/playground/model/Placements;",
        ),
        methodCall(
            definingClass = "Lkotlin/jvm/functions/Function1;",
            name = "invoke",
        ),
    ),
)
