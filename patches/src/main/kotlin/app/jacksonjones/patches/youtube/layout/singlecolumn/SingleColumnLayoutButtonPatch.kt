package app.jacksonjones.patches.youtube.layout.singlecolumn

import app.jacksonjones.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.jacksonjones.patches.youtube.shared.MainActivityOnCreateFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS =
    "Lapp/jacksonjones/extension/youtube/patches/SingleColumnLayoutButtonPatch;"

@Suppress("unused")
val singleColumnLayoutButtonPatch = bytecodePatch(
    name = "Single column layout button",
    description = "Adds a button to the top of the player on large screens in landscape, " +
        "which switches the watch page between the side by side layout and the single column layout.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    execute {
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            // The register of 'this' is above v15 in this method, so the range format is needed.
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->initialize(Landroid/app/Activity;)V"
        )

        // Many parts of the app read the orientation of the configuration themselves,
        // so the orientation of the configuration is changed whenever the system changes the configuration.
        MainActivityOnConfigurationChangedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->" +
                "onConfigurationChanged(Landroid/app/Activity;Landroid/content/res/Configuration;)V"
        )

        // The app lays out a large screen in landscape like in portrait while the single column layout is on.
        IsLandscapeFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->isLandscape(Landroid/content/Context;)Z
                move-result p0
                return p0
            """
        )

        // The layouts the server sends are given the same orientation as the layouts of the app.
        DeviceOrientationDataFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->getConfiguration(Landroid/content/res/Configuration;)Landroid/content/res/Configuration;
                move-result-object p1
            """
        )
    }
}
