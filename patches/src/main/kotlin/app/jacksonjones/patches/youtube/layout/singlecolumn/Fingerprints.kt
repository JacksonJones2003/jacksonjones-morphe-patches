package app.jacksonjones.patches.youtube.layout.singlecolumn

import app.jacksonjones.patches.youtube.shared.Constants.YOUTUBE_MAIN_ACTIVITY_CLASS_TYPE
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

/**
 * Gives the device orientation to the layouts the server sends, which can show or hide parts of the page,
 * such as the video title and the channel of the watch page.
 */
internal object DeviceOrientationDataFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/res/Configuration;", "Landroid/content/Context;"),
    filters = listOf(
        string("/device/orientation"),
        string("/device/is_in_multi_window_mode")
    )
)

internal object MainActivityOnConfigurationChangedFingerprint : Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY_CLASS_TYPE,
    name = "onConfigurationChanged",
    returnType = "V",
    parameters = listOf("Landroid/content/res/Configuration;")
)
