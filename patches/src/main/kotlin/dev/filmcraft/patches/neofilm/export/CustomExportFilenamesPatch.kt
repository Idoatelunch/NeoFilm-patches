package dev.filmcraft.patches.neofilm.export

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.shared.Constants

private const val EXPORT_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/ExportFilenameHook;"

private fun escapeSmaliString(value: String): String = buildString(value.length) {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

@Suppress("unused")
val customExportFilenamesPatch = patch(
    name = "Custom export filenames",
    description = "Customize exported photo filenames using {date}, {time}, {yyyy}, {MM}, {dd}, {HH}, {mm}, {ss}, {preset}, {seq}, {source}, and {ts} placeholders, plus optional gallery subfolder and JPEG quality.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(neofilmExtensionPatch)

    val nameTemplate by stringOption(
        key = "nameTemplate",
        default = "NeoFilm_{date}_{time}_{preset}_{seq}",
        values = mapOf(
            "Date + Time + Preset + Seq (Default)" to "NeoFilm_{date}_{time}_{preset}_{seq}",
            "ISO Date + Preset + Seq" to "{yyyy}-{MM}-{dd}_{HH}{mm}{ss}_{preset}_{seq}",
            "Film Roll Style (Preset + Seq)" to "{preset}_{seq}_{date}",
            "Compact Timestamp + Source" to "NF_{date}_{time}_{source}_{seq}"
        ),
        title = "Export naming template",
        description = "Template for exported photo names. Supported placeholders: {date}, {time}, {yyyy}, {MM}, {dd}, {HH}, {mm}, {ss}, {preset}, {seq}, {source}, {ts}.",
        validator = { it != null && it.trim().isNotEmpty() && !it.contains('/') && !it.contains('\\') }
    )

    val exportAlbum by stringOption(
        key = "exportAlbum",
        default = "Pictures/NeoFilm",
        values = mapOf(
            "Pictures/NeoFilm (Default)" to "Pictures/NeoFilm",
            "DCIM/NeoFilm" to "DCIM/NeoFilm",
            "Pictures/FilmRoll" to "Pictures/FilmRoll"
        ),
        title = "Gallery album directory",
        description = "MediaStore relative directory on Android 10+. Must begin with Pictures/ or DCIM/.",
        validator = { dir ->
            if (dir == null) return@stringOption false
            val trimmed = dir.trim().trimEnd('/')
            (trimmed.startsWith("Pictures/") || trimmed.startsWith("DCIM/")) &&
                !trimmed.contains("..") && trimmed.length <= 64
        }
    )

    val jpegQuality by intOption(
        key = "jpegQuality",
        default = 95,
        values = mapOf(
            "Maximum (100)" to 100,
            "High — Default (95)" to 95,
            "Balanced (90)" to 90,
            "Compact (85)" to 85
        ),
        title = "JPEG export quality",
        description = "Compression quality (70 to 100) for camera, Darkroom, and Studio JPEG exports.",
        validator = { it != null && it in 70..100 }
    )

    execute {
        val pattern = (nameTemplate ?: "NeoFilm_{date}_{time}_{preset}_{seq}").trim()
        val folder = (exportAlbum ?: "Pictures/NeoFilm").trim().trimEnd('/')
        val quality = (jpegQuality ?: 95).coerceIn(70, 100)
        val escapedFolder = escapeSmaliString(folder)

        // 1. Bake chosen pattern into ExportFilenameHook.getFilenamePattern()
        ExportHookPatternGetterFingerprint.method.returnEarly(pattern)

        // 2. Track active film preset in FilmToneEngine.applyFilmFilter and SettingsRepositoryImpl.setSelectedFilmId
        FilmToneEngineApplyFilterFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p5
                move-object/from16 v1, p4
                invoke-static { v0, v1 }, $EXPORT_HOOK_CLASS->recordPreset(Ljava/lang/String;Ljava/lang/String;)V
            """
        )

        SetSelectedFilmIdFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXPORT_HOOK_CLASS->recordPresetId(Ljava/lang/String;)V"
        )

        // 3. Patch central JPEG exporter (pa.a.u): filename, JPEG quality, and subfolder.
        // Apply bottom-to-top so instruction indexes remain valid!
        CentralGalleryExportFingerprint.let { match ->
            val qualityMatch = match.instructionMatches[1]
            val folderMatch = match.instructionMatches[4]

            val folderReg = folderMatch.getInstruction<OneRegisterInstruction>().registerA
            val qualityReg = qualityMatch.getInstruction<OneRegisterInstruction>().registerA

            match.method.apply {
                if (folder != "Pictures/NeoFilm") {
                    replaceInstruction(folderMatch.index, "const-string v$folderReg, \"$escapedFolder\"")
                }
                if (quality != 95) {
                    replaceInstruction(qualityMatch.index, "const/16 v$qualityReg, $quality")
                }
                addInstructions(
                    0,
                    """
                        move-object/from16 v0, p0
                        move-object/from16 v1, p2
                        move-wide/from16 v2, p3
                        invoke-static { v0, v1, v2, v3 }, $EXPORT_HOOK_CLASS->formatGalleryName(Landroid/content/Context;Ljava/lang/String;J)Ljava/lang/String;
                        move-result-object v0
                        move-object/from16 p2, v0
                    """
                )
            }
        }

        // Helper for direct ContentValues.put("_display_name", nameReg) + relative_path hooks
        fun patchDirectExporter(
            putDisplayNameIndex: Int,
            putDisplayNameRegs: List<Int>,
            folderIndex: Int,
            folderReg: Int,
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            sourceTag: String,
            extension: String
        ) {
            // Bottom-to-top edits preserve instruction indices.
            if (folder != "Pictures/NeoFilm") {
                method.replaceInstruction(folderIndex, "const-string v$folderReg, \"$escapedFolder\"")
            }
            val valueReg = putDisplayNameRegs[2] // invoke-virtual { contentValues, keyReg, valueReg }
            val keyReg = putDisplayNameRegs[1]
            // Avoid clobbering contentValues (regs[0]) or keyReg (regs[1]) by using findFreeRegister or cloning?
            // Even cleaner: invoke-static on valueReg + two fresh string consts via temporary registers!
            // Let's use a 1-arg wrapper per sourceTag+extension so ZERO extra registers are needed!
            val helperMethod = when (sourceTag) {
                "RAW" -> "formatDirectRawName"
                "COLLAGE" -> "formatDirectCollageName"
                else -> "formatDirectCameraName"
            }
            method.addInstructions(
                putDisplayNameIndex,
                """
                    invoke-static/range { v$valueReg .. v$valueReg }, $EXPORT_HOOK_CLASS->$helperMethod(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$valueReg
                """
            )
        }

        // 4. Patch RAW DNG saver
        SaveDngToMediaStoreFingerprint.let { match ->
            val putMatch = match.instructionMatches[3]
            val folderMatch = match.instructionMatches[5]
            patchDirectExporter(
                putDisplayNameIndex = putMatch.index,
                putDisplayNameRegs = putMatch.instruction.registersUsed,
                folderIndex = folderMatch.index,
                folderReg = folderMatch.getInstruction<OneRegisterInstruction>().registerA,
                method = match.method,
                sourceTag = "RAW",
                extension = ".dng"
            )
        }

        // 5. Patch direct unfiltered JPEG capture path in CameraManagerImpl.takePhoto
        TakePhotoDirectExportFingerprint.let { match ->
            val putMatch = match.instructionMatches[3]
            val folderMatch = match.instructionMatches[4]
            patchDirectExporter(
                putDisplayNameIndex = putMatch.index,
                putDisplayNameRegs = putMatch.instruction.registersUsed,
                folderIndex = folderMatch.index,
                folderReg = folderMatch.getInstruction<OneRegisterInstruction>().registerA,
                method = match.method,
                sourceTag = "CAM",
                extension = ".jpg"
            )
        }

        // 6. Patch Collage exporter
        CollageExportFingerprint.let { match ->
            val putMatch = match.instructionMatches[2]
            val folderMatch = match.instructionMatches[3]
            patchDirectExporter(
                putDisplayNameIndex = putMatch.index,
                putDisplayNameRegs = putMatch.instruction.registersUsed,
                folderIndex = folderMatch.index,
                folderReg = folderMatch.getInstruction<OneRegisterInstruction>().registerA,
                method = match.method,
                sourceTag = "COLLAGE",
                extension = ".jpg"
            )
        }
    }
}
