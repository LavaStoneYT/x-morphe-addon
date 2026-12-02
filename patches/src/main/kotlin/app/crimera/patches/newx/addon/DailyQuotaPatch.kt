package app.crimera.patches.newx.addon

import app.crimera.patches.newx.models.newXTimelineModelAdapterPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXTextInput
import app.crimera.patches.newx.timeline.newXTimelineFilterPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.InputKind
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val dailyQuotaPatch =
    bytecodePatch(
        name = "NewX: Daily post quota",
        description = "Limits unique posts shown per day on Home and Search (0 = off) and shows an end card after the last post within the quota.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        dependsOn(newXTimelineModelAdapterPatch, newXTimelineFilterPatch)

        newXTextInput(
            id = "newx.content.daily_quota_home",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_daily_quota_home"),
            order = 500,
            defaultValue = "0",
            inputKind = InputKind.TEXT,
        )
        newXTextInput(
            id = "newx.content.daily_quota_search",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_daily_quota_search"),
            order = 501,
            defaultValue = "0",
            inputKind = InputKind.TEXT,
        )
    }
