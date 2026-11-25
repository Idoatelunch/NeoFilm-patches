package dev.filmcraft.patches.neofilm.preferences

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.shared.Constants

private const val PREFS_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/CameraPrefsHook;"

@Suppress("unused")
val rememberCameraPreferencesPatch = patch(
    name = "Remember camera preferences",
    description = "Preserves camera zoom ratio and flash toggle state across app launches (complementing NeoFilm's existing DataStore preferences). Respects hardware lens zoom limits, flash capability, and Reset All Settings.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(neofilmExtensionPatch)

    val rememberZoom by booleanOption(
        key = "rememberZoom",
        default = true,
        title = "Remember zoom ratio",
        description = "Restores the last selected zoom ratio on startup (clamped safely to the active lens bounds)."
    )

    val rememberFlash by booleanOption(
        key = "rememberFlash",
        default = true,
        title = "Remember flash state",
        description = "Restores whether flash was enabled on startup (ignored automatically on lenses without flash)."
    )

    execute {
        val persistZoom = rememberZoom != false
        val persistFlash = rememberFlash != false

        if (!persistZoom && !persistFlash) {
            return@execute
        }

        // 1. Dynamically discover CameraUiState class, its isFlashEnabled & zoomRatio fields,
        //    and their exact constructor parameter slot offsets (zero hardcoded obfuscated names).
        val uiStateClass = CameraUiStateToStringFingerprint.originalClassDef
        val toStringInsns = CameraUiStateToStringFingerprint.originalMethod.implementation!!.instructions.toList()
        val flashMatchIdx = CameraUiStateToStringFingerprint.instructionMatches[0].index
        val zoomMatchIdx = CameraUiStateToStringFingerprint.instructionMatches[1].index

        fun findNextFieldName(startIdx: Int, expectedOpcode: Opcode): String {
            for (i in (startIdx + 1)..minOf(startIdx + 6, toStringInsns.lastIndex)) {
                val insn = toStringInsns[i]
                if (insn.opcode == expectedOpcode && insn is ReferenceInstruction) {
                    val ref = insn.reference as? FieldReference
                    if (ref != null && ref.definingClass == uiStateClass.type) {
                        return ref.name
                    }
                }
            }
            throw PatchException("Could not resolve CameraUiState field after instruction $startIdx")
        }

        val flashFieldName = findNextFieldName(flashMatchIdx, Opcode.IGET_BOOLEAN)
        val zoomFieldName = findNextFieldName(zoomMatchIdx, Opcode.IGET)

        val uiStateCtor = uiStateClass.methods.firstOrNull { method ->
            method.name == "<init>" && method.parameterTypes.size > 50
        } ?: throw PatchException("Could not find primary CameraUiState constructor in ${uiStateClass.type}")

        val ctorImpl = uiStateCtor.implementation
            ?: throw PatchException("CameraUiState constructor has no implementation")
        val ctorInsns = ctorImpl.instructions.toList()
        val ctorFirstParamReg = ctorImpl.registerCount - (
            1 + uiStateCtor.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
        )

        fun findParamSlotOffsetForField(fieldName: String): Int {
            for (i in ctorInsns.indices) {
                val insn = ctorInsns[i]
                if ((insn.opcode == Opcode.IPUT || insn.opcode == Opcode.IPUT_BOOLEAN) &&
                    insn is ReferenceInstruction && insn is TwoRegisterInstruction
                ) {
                    val ref = insn.reference as? FieldReference ?: continue
                    if (ref.definingClass == uiStateClass.type && ref.name == fieldName) {
                        var srcReg = insn.registerA
                        // If value was moved from a parameter register just prior (move/from16 vX, pY), trace it back.
                        if (srcReg < ctorFirstParamReg && i > 0) {
                            val prev = ctorInsns[i - 1]
                            if (prev is TwoRegisterInstruction && prev.registerA == srcReg) {
                                srcReg = prev.registerB
                            }
                        }
                        if (srcReg >= ctorFirstParamReg) {
                            return srcReg - ctorFirstParamReg
                        }
                    }
                }
            }
            throw PatchException("Could not map CameraUiState field '$fieldName' to constructor parameter register")
        }

        val flashParamOffset = findParamSlotOffsetForField(flashFieldName)
        val zoomParamOffset = findParamSlotOffsetForField(zoomFieldName)

        // 2. Patch CameraViewModel.<init> so initial CameraUiState has restored zoom & flash
        CameraViewModelInitFingerprint.method.apply {
            val vmInsns = implementation!!.instructions.toList()
            val invokeIdx = vmInsns.indexOfFirst { insn ->
                insn is ReferenceInstruction &&
                    (insn.reference as? MethodReference)?.let {
                        it.definingClass == uiStateClass.type &&
                            it.name == "<init>" &&
                            it.parameterTypes.size == uiStateCtor.parameterTypes.size
                    } == true
            }
            if (invokeIdx < 0) {
                throw PatchException("Could not locate CameraUiState instantiation in CameraViewModel.<init>")
            }

            val ctorCallRegs = vmInsns[invokeIdx].registersUsed
            val flashArgReg = ctorCallRegs[flashParamOffset]
            val zoomArgReg = ctorCallRegs[zoomParamOffset]

            val smali = buildString {
                if (persistFlash) {
                    appendLine("invoke-static/range { v$flashArgReg .. v$flashArgReg }, $PREFS_HOOK_CLASS->getInitialFlash(Z)Z")
                    appendLine("move-result v$flashArgReg")
                }
                if (persistZoom) {
                    appendLine("invoke-static/range { v$zoomArgReg .. v$zoomArgReg }, $PREFS_HOOK_CLASS->getInitialZoom(F)F")
                    appendLine("move-result v$zoomArgReg")
                }
            }
            addInstructions(invokeIdx, smali)
        }

        // 3. Patch CameraManagerImpl.<init> so initial targetZoomRatio & isFlashEnabled match restored values
        CameraManagerInitFingerprint.let { match ->
            val iputIndex = match.instructionMatches.first().index
            val iputInsn = match.instructionMatches.first().getInstruction<TwoRegisterInstruction>()
            val zoomReg = iputInsn.registerA
            val thisReg = iputInsn.registerB
            val smali = buildString {
                if (persistFlash) {
                    appendLine("const/4 v$zoomReg, 0x0")
                    appendLine("invoke-static/range { v$zoomReg .. v$zoomReg }, $PREFS_HOOK_CLASS->getInitialFlash(Z)Z")
                    appendLine("move-result v$zoomReg")
                    appendLine("iput-boolean v$zoomReg, v$thisReg, Lcom/zerodev/neofilm/data/camera/CameraManagerImpl;->isFlashEnabled:Z")
                    appendLine("const/high16 v$zoomReg, 0x3f800000")
                }
                if (persistZoom) {
                    appendLine("invoke-static/range { v$zoomReg .. v$zoomReg }, $PREFS_HOOK_CLASS->getInitialZoom(F)F")
                    appendLine("move-result v$zoomReg")
                }
            }
            match.method.addInstructions(iputIndex, smali)
        }

        // 4. Persist zoom & flash changes whenever CameraManagerImpl receives updates
        if (persistZoom) {
            CameraManagerSetZoomRatioFingerprint.method.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $PREFS_HOOK_CLASS->onZoomChanged(F)V"
            )
        }

        if (persistFlash) {
            CameraManagerSetFlashEnabledFingerprint.method.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $PREFS_HOOK_CLASS->onFlashChanged(Z)V"
            )
        }

        // 5. Clear remembered preferences when user triggers "Reset All Settings"
        ResetAllSettingsFingerprint.method.addInstructions(
            0,
            "invoke-static {}, $PREFS_HOOK_CLASS->onResetAllSettings()V"
        )
    }
}
