package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val AVPLAY_2_3_4 = Compatibility(
        name = "AvPlay",
        packageName = "com.av.playground",
        apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "2.3.4"))
    )
}
