package app.jacksonjones.patches.youtube.layout.tabletop

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.string

/**
 * The fold states of the app. The clamshell state is the tabletop mode,
 * where the device is half opened and the fold is horizontal.
 */
internal object ClamshellStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("ClamshellState{foldPositionY=")
    )
)

internal object BookStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("BookState{foldPositionX=")
    )
)

internal object FlatStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("FlatState{}")
    )
)

internal object NonFoldingStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("NonFoldingState{}")
    )
)

/**
 * If the player lets the watch page size the video, instead of fitting the video in the player.
 * The app does not let the watch page size the video in fullscreen.
 */
internal object PlayerViewUsesWatchLayoutFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/player/YouTubePlayerViewNotForReflection;",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf()
)
