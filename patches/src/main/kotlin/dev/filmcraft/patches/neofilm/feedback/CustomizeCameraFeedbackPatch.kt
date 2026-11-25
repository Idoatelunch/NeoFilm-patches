package dev.filmcraft.patches.neofilm.feedback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.shared.Constants

private const val FEEDBACK_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/CameraFeedbackHook;"

private fun Float.toHexBits(): String = "0x" + java.lang.Integer.toHexString(java.lang.Float.floatToRawIntBits(this))

@Suppress("unused")
val customizeCameraFeedbackPatch = patch(
    name = "Customize camera feedback",
    description = "Configure shutter audio volume and playback pitch, optionally mute the film-roll reload sound, and customize mechanical shutter haptic strength.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(neofilmExtensionPatch)

    val shutterVolumePercent by intOption(
        key = "shutterVolumePercent",
        default = 75,
        values = mapOf(
            "Full (100%)" to 100,
            "Balanced (75%)" to 75,
            "Subtle (45%)" to 45,
            "Quiet (20%)" to 20,
            "Muted (0%)" to 0
        ),
        title = "Shutter volume (%)",
        description = "Relative playback volume percentage for shutter sounds (0 to 100).",
        validator = { it != null && it in 0..100 }
    )

    val shutterPitchPercent by intOption(
        key = "shutterPitchPercent",
        default = 100,
        values = mapOf(
            "Deep mechanical (85%)" to 85,
            "Default (100%)" to 100,
            "Crisp fast (115%)" to 115
        ),
        title = "Shutter playback pitch (%)",
        description = "SoundPool playback speed/pitch percentage for shutter audio (50 to 150).",
        validator = { it != null && it in 50..150 }
    )

    val disableReloadSound by booleanOption(
        key = "disableReloadSound",
        default = false,
        title = "Mute film-roll reload sound",
        description = "Silences the reload sound when switching film rolls while preserving shutter sounds."
    )

    val hapticStyle by stringOption(
        key = "hapticStyle",
        default = "default",
        values = mapOf(
            "Default (NeoFilm mechanical)" to "default",
            "Light (Clock tick)" to "light",
            "Heavy (Firm mechanical)" to "heavy",
            "Off (Disable custom shutter haptics)" to "off"
        ),
        title = "Mechanical haptic profile",
        description = "Customizes the haptic vibration style triggered by shutter and mechanical controls.",
        validator = { it in setOf("default", "light", "heavy", "off") }
    )

    execute {
        val vol = ((shutterVolumePercent ?: 75).coerceIn(0, 100)) / 100.0f
        val pitch = ((shutterPitchPercent ?: 100).coerceIn(50, 150)) / 100.0f
        val muteReload = disableReloadSound == true
        val hapticCode = when (hapticStyle) {
            "light" -> 1
            "heavy" -> 2
            "off" -> 3
            else -> 0
        }

        fun applySoundPoolTuning(fingerprint: Fingerprint, volume: Float, rate: Float) {
            val playMatch = fingerprint.instructionMatches.first()
            val regs = playMatch.instruction.registersUsed
            // invoke-virtual/range { soundPool, soundId, leftVol, rightVol, priority, loop, rate }
            val leftVolReg = regs[2]
            val rightVolReg = regs[3]
            val rateReg = regs[6]

            fingerprint.method.addInstructions(
                playMatch.index,
                """
                    const v$leftVolReg, ${volume.toHexBits()}
                    const v$rightVolReg, ${volume.toHexBits()}
                    const v$rateReg, ${rate.toHexBits()}
                """
            )
        }

        applySoundPoolTuning(PlayShutterSoundFingerprint, vol, pitch)
        applySoundPoolTuning(PreviewShutterSoundFingerprint, vol, pitch)

        if (muteReload) {
            PlayReloadSoundFingerprint.method.returnEarly()
        } else {
            applySoundPoolTuning(PlayReloadSoundFingerprint, vol, 1.0f)
        }

        val hapticMethod = MechanicalHapticHelperFingerprint.method
        if (hapticCode != 0) {
            hapticMethod.addInstructions(
                0,
                """
                    const/4 v0, $hapticCode
                    invoke-static { p0, v0 }, $FEEDBACK_HOOK_CLASS->performCustomHaptic(Landroid/view/View;I)V
                    return-void
                """
            )
        }
    }
}
