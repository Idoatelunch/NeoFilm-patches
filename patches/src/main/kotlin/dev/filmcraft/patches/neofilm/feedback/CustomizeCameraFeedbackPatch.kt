package dev.filmcraft.patches.neofilm.feedback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.floatOption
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

    val shutterVolume by floatOption(
        key = "shutterVolume",
        default = 0.75f,
        values = mapOf(
            "Full (100%)" to 1.0f,
            "Balanced (75%)" to 0.75f,
            "Subtle (45%)" to 0.45f,
            "Quiet (20%)" to 0.20f,
            "Muted (0%)" to 0.0f
        ),
        title = "Shutter volume",
        description = "Relative playback volume for shutter sounds (0.0 to 1.0).",
        validator = { it != null && it in 0.0f..1.0f }
    )

    val shutterPitch by floatOption(
        key = "shutterPitch",
        default = 1.0f,
        values = mapOf(
            "Deep mechanical (0.85x)" to 0.85f,
            "Default (1.0x)" to 1.0f,
            "Crisp fast (1.15x)" to 1.15f
        ),
        title = "Shutter playback pitch",
        description = "SoundPool playback rate for shutter audio (0.5 to 1.5).",
        validator = { it != null && it in 0.5f..1.5f }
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
        val vol = (shutterVolume ?: 0.75f).coerceIn(0.0f, 1.0f)
        val pitch = (shutterPitch ?: 1.0f).coerceIn(0.5f, 1.5f)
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
