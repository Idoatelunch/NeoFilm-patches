package dev.filmcraft.patches.neofilm.camerainfo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.shared.Constants

private const val CAMERA_INFO_CLASS = "Ldev/filmcraft/extension/neofilm/CameraInfoDialog;"
private const val DIAGNOSTIC_CASE_SENTINEL = 99

@Suppress("unused")
val cameraHardwareInfoPatch = patch(
    name = "Camera hardware info",
    description = "Makes Settings → About → VERSION clickable to open a vintage-styled Camera2 hardware diagnostics viewer showing real sensors, physical lenses, focal lengths, RAW/manual capabilities, ISO/shutter ranges, resolutions, and Camera2 Extensions.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(neofilmExtensionPatch)

    execute {
        val aboutMatch = SettingsAboutCardFingerprint
        val aboutMethod = aboutMatch.method
        val insns = aboutMethod.implementation!!.instructions.toList()

        val permIdx = aboutMatch.instructionMatches[1].index
        val versionTitleIdx = aboutMatch.instructionMatches[2].index
        val versionTemplateIdx = aboutMatch.instructionMatches[3].index

        // 1. Dynamically locate the Context field on the Settings About lambda class
        val contextField = aboutMatch.originalClassDef.instanceFields.firstOrNull {
            it.type == "Landroid/content/Context;"
        } ?: throw PatchException("Could not locate Context field on Settings About card")

        // 2. Dynamically locate the Context-capturing Function0 lambda class (e.g. ba/h)
        //    instantiated right after settings_permissions_title
        var lambdaCtorRef: MethodReference? = null
        for (i in permIdx until versionTitleIdx) {
            val insn = insns[i]
            if (insn.opcode == Opcode.INVOKE_DIRECT && insn is ReferenceInstruction) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.name == "<init>" &&
                    ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0] == "Landroid/content/Context;" &&
                    ref.parameterTypes[1] == "I"
                ) {
                    lambdaCtorRef = ref
                    break
                }
            }
        }
        val resolvedLambdaCtor = lambdaCtorRef
            ?: throw PatchException("Could not locate Context action lambda constructor in Settings About card")

        // 3. Dynamically locate Compose clickable helper & Modifier.Companion register
        var clickableMethodRef: MethodReference? = null
        var modifierCompanionReg = -1
        for (i in versionTitleIdx - 1 downTo permIdx) {
            val insn = insns[i]
            if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.definingClass.startsWith("Landroidx/compose/foundation/") &&
                    ref.parameterTypes.size == 5 &&
                    ref.parameterTypes[1] == "Z" &&
                    ref.parameterTypes[2] == "Ljava/lang/String;" &&
                    ref.parameterTypes[4] == "I"
                ) {
                    clickableMethodRef = ref
                    modifierCompanionReg = insn.registersUsed[0]
                    break
                }
            }
        }
        val resolvedClickable = clickableMethodRef
            ?: throw PatchException("Could not locate Compose clickable helper in Settings About card")

        // 4. Dynamically locate Unit.INSTANCE field from the end of Settings About invoke()
        var unitFieldRef: FieldReference? = null
        for (i in insns.lastIndex downTo versionTemplateIdx) {
            val insn = insns[i]
            if (insn.opcode == Opcode.SGET_OBJECT && insn is ReferenceInstruction) {
                unitFieldRef = insn.reference as? FieldReference
                if (unitFieldRef != null) break
            }
        }
        val resolvedUnitField = unitFieldRef
            ?: throw PatchException("Could not locate Unit.INSTANCE field in Settings About card")

        // 5. Locate the SettingsRow call for VERSION right after settings_version_template
        var versionRowIndex = -1
        for (i in (versionTemplateIdx + 1)..minOf(versionTemplateIdx + 15, insns.lastIndex)) {
            val insn = insns[i]
            if ((insn.opcode == Opcode.INVOKE_STATIC_RANGE || insn.opcode == Opcode.INVOKE_STATIC) &&
                insn is ReferenceInstruction
            ) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.parameterTypes.size == 7 &&
                    ref.parameterTypes[0] == "Ljava/lang/String;" &&
                    ref.parameterTypes[1] == "Ljava/lang/String;" &&
                    ref.parameterTypes[5] == "I" &&
                    ref.parameterTypes[6] == "I"
                ) {
                    versionRowIndex = i
                    break
                }
            }
        }
        if (versionRowIndex < 0) {
            throw PatchException("Could not locate VERSION SettingsRow invocation")
        }

        val rowRegs = insns[versionRowIndex].registersUsed
        val subtitleReg = rowRegs[1]
        val modifierReg = rowRegs[2]
        val defaultMaskReg = rowRegs[6]

        // Find the local `this` register (p0 or copied at method start)
        val p0Reg = aboutMethod.implementation!!.registerCount - (1 + aboutMethod.parameterTypes.size)
        val excluded = (rowRegs + modifierCompanionReg + p0Reg).distinct().toIntArray()
        val regProvider = aboutMethod.getFreeRegisterProvider(versionRowIndex, 4, *excluded)
        val ctxReg = regProvider.getFreeRegister4Bit()
        val handlerReg = regProvider.getFreeRegister4Bit()
        val caseReg = regProvider.getFreeRegister4Bit()
        val nullReg = regProvider.getFreeRegister4Bit()

        // 6. Intercept our sentinel case (99) inside the dynamically resolved lambda class's invoke()
        val lambdaClass = mutableClassDefBy(resolvedLambdaCtor.definingClass)
        val lambdaCaseField = lambdaClass.instanceFields.firstOrNull { it.type == "I" }
            ?: throw PatchException("Could not find int switch field on ${lambdaClass.type}")
        val lambdaCtxField = lambdaClass.instanceFields.firstOrNull { it.type == "Landroid/content/Context;" }
            ?: throw PatchException("Could not find Context field on ${lambdaClass.type}")
        val lambdaInvoke = lambdaClass.methods.firstOrNull {
            it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Could not find invoke() on ${lambdaClass.type}")

        lambdaInvoke.addInstructionsWithLabels(
            0,
            """
                iget v0, p0, ${lambdaClass.type}->${lambdaCaseField.name}:I
                const/16 v1, $DIAGNOSTIC_CASE_SENTINEL
                if-ne v0, v1, :original_action
                iget-object v0, p0, ${lambdaClass.type}->${lambdaCtxField.name}:Landroid/content/Context;
                invoke-static { v0 }, $CAMERA_INFO_CLASS->show(Landroid/content/Context;)V
                sget-object v0, ${resolvedUnitField.definingClass}->${resolvedUnitField.name}:${resolvedUnitField.type}
                return-object v0
                :original_action
                nop
            """
        )

        // 7. Patch VERSION row in Settings About card:
        //    - Format subtitle -> "v1.6.5  •  Camera Info"
        //    - Attach clickable Modifier invoking our sentinel lambda
        //    - Clear modifier default-arg mask (0x4 -> 0x0) so Compose applies the clickable Modifier
        aboutMethod.addInstructions(
            versionRowIndex,
            """
                invoke-static/range { v$subtitleReg .. v$subtitleReg }, $CAMERA_INFO_CLASS->formatVersionSubtitle(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$subtitleReg
                move-object/from16 v$ctxReg, p0
                iget-object v$ctxReg, v$ctxReg, ${aboutMatch.originalClassDef.type}->${contextField.name}:Landroid/content/Context;
                new-instance v$handlerReg, ${resolvedLambdaCtor.definingClass}
                const/16 v$caseReg, $DIAGNOSTIC_CASE_SENTINEL
                invoke-direct { v$handlerReg, v$ctxReg, v$caseReg }, ${resolvedLambdaCtor.definingClass}-><init>(Landroid/content/Context;I)V
                const/4 v$ctxReg, 0x0
                const/4 v$nullReg, 0x0
                const/4 v$caseReg, 0x7
                invoke-static { v$modifierCompanionReg, v$ctxReg, v$nullReg, v$handlerReg, v$caseReg }, ${resolvedClickable.definingClass}->${resolvedClickable.name}(${resolvedClickable.parameterTypes.joinToString("")})${resolvedClickable.returnType}
                move-result-object v$modifierReg
                const/4 v$defaultMaskReg, 0x0
            """
        )
    }
}
