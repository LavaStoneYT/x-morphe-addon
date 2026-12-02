package app.crimera.patches.newx.addon

import app.crimera.patches.newx.models.newXTimelineModelAdapterPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXTextInput
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.timeline.newXTimelineFilterPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.InputKind
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val pornTriggerFilterPatch =
    bytecodePatch(
        name = "NewX: Porn-trigger filter",
        description = "Hides porn-trigger posts using an offline keyword list plus Gemini Decision 1 / Cloudflare Clef models. Posts are sent to Google/Cloudflare for scanning.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        dependsOn(newXTimelineModelAdapterPatch, newXTimelineFilterPatch)

        newXToggle(
            id = "newx.content.porn_trigger_filter",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_porn_trigger_filter"),
            order = 510,
            defaultValue = false,
        )
        newXTextInput(
            id = "newx.content.porn_trigger_threshold",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_porn_trigger_threshold"),
            order = 511,
            defaultValue = "0.10",
            inputKind = InputKind.TEXT,
        )
        newXTextInput(
            id = "newx.content.porn_trigger_gemini_key",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_porn_trigger_gemini_key"),
            order = 512,
            defaultValue = "",
            inputKind = InputKind.TEXT,
        )
        newXTextInput(
            id = "newx.content.porn_trigger_cf_token",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_porn_trigger_cf_token"),
            order = 513,
            defaultValue = "",
            inputKind = InputKind.TEXT,
        )
        newXTextInput(
            id = "newx.content.porn_trigger_cf_account",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_porn_trigger_cf_account"),
            order = 514,
            defaultValue = "",
            inputKind = InputKind.TEXT,
        )
    }
