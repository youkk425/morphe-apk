package app.template.patches.avplay

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val removeAppRecommendationsPatch = patch(
    name = "Remove app recommendations",
    description = "Removes the app recommendation entry from the main and HuangGuo link entrance rows.",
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
        val mainEntrance = AppRecommendMainFingerprint.match()
        val mainAppRecommendIndex = mainEntrance.instructionMatches[0].index
        val plusIndex = mainEntrance.instructionMatches[1].index
        mainEntrance.method.replaceInstruction(
            plusIndex,
            "check-cast v0, Ljava/util/List;",
        )
        mainEntrance.method.removeInstruction(plusIndex + 1)
        mainEntrance.method.removeInstruction(mainAppRecommendIndex)
        mainEntrance.method.removeInstruction(mainAppRecommendIndex - 1)

        val huangGuoEntrance = AppRecommendHuangGuoFingerprint.match()
        val appRecommendIndex = huangGuoEntrance.instructionMatches[0].index
        huangGuoEntrance.method.removeInstructions(appRecommendIndex, 2)

        val topBar = AppRecommendTopBarFingerprint.match()
        val compactResultIndex = topBar.instructionMatches[1].index
        topBar.method.replaceInstruction(compactResultIndex, "const/4 v0, 0x0")
    }
}

object AppRecommendMainFingerprint : Fingerprint(
    definingClass = "Lcom/javrocket/playground/ui/card/LinkEntranceCardKt;",
    name = "LinkEntranceCard",
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/ui/Modifier;",
        "Lkotlin/jvm/functions/Function1;",
        "Landroidx/window/core/layout/WindowSizeClass;",
        "Landroidx/compose/runtime/Composer;",
        "I",
        "I",
    ),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/javrocket/playground/ui/card/LinkEntrance\$AppRecommend;",
            name = "INSTANCE",
            type = "Lcom/javrocket/playground/ui/card/LinkEntrance\$AppRecommend;",
        ),
        methodCall(
            definingClass = "Lkotlin/collections/CollectionsKt;",
            name = "plus",
            parameters = listOf("Ljava/util/Collection;", "Ljava/lang/Object;"),
            returnType = "Ljava/util/List;",
        ),
    ),
)

object AppRecommendHuangGuoFingerprint : Fingerprint(
    definingClass = "Lcom/javrocket/playground/ui/huangguo/HuangGuoLinkEntranceCardKt;",
    name = "huangGuoLinkEntrances",
    returnType = "Ljava/util/List;",
    parameters = listOf("Landroidx/window/core/layout/WindowSizeClass;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/javrocket/playground/ui/huangguo/HuangGuoLinkEntrance;",
            name = "APP_RECOMMEND",
            type = "Lcom/javrocket/playground/ui/huangguo/HuangGuoLinkEntrance;",
        ),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "add",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Z",
        ),
    ),
)

object AppRecommendTopBarFingerprint : Fingerprint(
    definingClass = "Lcom/javrocket/playground/ui/main/NavigationScreenKt;",
    name = "NavigationScreen\$lambda\$33\$0",
    returnType = "Lkotlin/Unit;",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/javrocket/playground/ui/util/WindowsUtilsKt;",
            name = "isCompact",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(
            definingClass = "Landroidx/compose/runtime/Composer;",
            name = "startReplaceGroup",
        ),
        methodCall(
            definingClass = "Lcom/javrocket/playground/ui/main/ComposableSingletons\$NavigationScreenKt;",
            name = "getLambda\$1772513259\$AvPlay_composeApp",
            returnType = "Lkotlin/jvm/functions/Function2;",
        ),
    ),
)
