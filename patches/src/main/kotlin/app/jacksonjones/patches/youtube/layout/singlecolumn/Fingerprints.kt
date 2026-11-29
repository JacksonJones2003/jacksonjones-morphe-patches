package app.jacksonjones.patches.youtube.layout.singlecolumn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The screen size helpers of the app.
 */
internal object DisplaySizePropertyFingerprint : Fingerprint(
    filters = listOf(
        string("sys.display-size")
    )
)

/**
 * The helper the app uses to find if the screen is in landscape, which decides if the watch page
 * on a large screen shows the video and the related videos side by side.
 */
internal object IsLandscapeFingerprint : Fingerprint(
    classFingerprint = DisplaySizePropertyFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        fieldAccess(definingClass = "Landroid/content/res/Configuration;", name = "orientation"),
        literal(2)
    )
)
