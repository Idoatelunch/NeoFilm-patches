package dev.filmcraft.patches.neofilm.analog

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigInt
import dev.filmcraft.patches.neofilm.shared.pairIpCompatibilityPatch
import dev.filmcraft.patches.shared.Constants

private const val ANALOG_ENGINE_CLASS = "Ldev/filmcraft/extension/neofilm/AnalogImperfectionsEngine;"
private const val FILTER_COROUTINE_CLASS = "Lcom/zerodev/neofilm/data/film/FilmToneEngine\$applyFilmFilter\$2;"

@Suppress("unused")
val analogImperfectionsPatch = patch(
    name = "Analog imperfections",
    description = "Reuses NeoFilm's bitmap rendering pipeline (prior to frame borders) to add subtle, configurable 35mm organic aging: per-shot emulsion color drift, asymmetric aged-edge patina, subtle vintage optical corner falloff, and resolution-scaled micro-dust/fibers. Patch-time options serve as initial defaults and can be adjusted live in NeoFilm → Settings → FilmCraft.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(pairIpCompatibilityPatch, neofilmExtensionPatch)

    val intensity by intOption(
        key = "intensity",
        default = 35,
        values = mapOf(
            "Subtle (20%)" to 20,
            "Classic 35mm — Default (35%)" to 35,
            "Vintage Roll (55%)" to 55,
            "Heavily Aged (80%)" to 80
        ),
        title = "Aging intensity",
        description = "Initial default master strength of organic analog imperfections (0 to 100).",
        validator = { it != null && it in 0..100 }
    )

    val enableColorDrift by booleanOption(
        key = "enableColorDrift",
        default = true,
        title = "Emulsion color drift",
        description = "Initial default for subtle per-shot warm, cool, or archival color-cast variation."
    )

    val enableOrganicDust by booleanOption(
        key = "enableOrganicDust",
        default = true,
        title = "Organic micro-dust & fibers",
        description = "Initial default for unique, resolution-scaled micro-dust specks and delicate cellulose fibers."
    )

    val enableEdgePatina by booleanOption(
        key = "enableEdgePatina",
        default = true,
        title = "Aged edge patina",
        description = "Initial default for subtle asymmetric warm edge discoloration mimicking vintage camera light seals."
    )

    val enableOpticalVignette by booleanOption(
        key = "enableOpticalVignette",
        default = true,
        title = "Vintage optical vignette",
        description = "Initial default for subtle off-center lens corner falloff characteristic of classic rangefinders."
    )

    val randomizeEveryRender by booleanOption(
        key = "randomizeEveryRender",
        default = false,
        title = "Randomize on every render",
        description = "Initial default for regenerating fresh random aging on every Darkroom preview or export."
    )

    execute {
        // 1. Register patch installation & patch-time initial defaults in FilmCraftConfig
        setFilmCraftConfigBoolean("isAnalogPatchInstalled", true)
        setFilmCraftConfigBoolean("defaultAnalogEnabled", true)
        setFilmCraftConfigInt("defaultAnalogIntensity", (intensity ?: 35).coerceIn(0, 100))
        setFilmCraftConfigBoolean("defaultAnalogColorDrift", enableColorDrift != false)
        setFilmCraftConfigBoolean("defaultAnalogOrganicDust", enableOrganicDust != false)
        setFilmCraftConfigBoolean("defaultAnalogEdgePatina", enableEdgePatina != false)
        setFilmCraftConfigBoolean("defaultAnalogOpticalVignette", enableOpticalVignette != false)
        setFilmCraftConfigBoolean("defaultAnalogRandomize", randomizeEveryRender == true)

        // 2. Locate all applyDustAndScratches invocations across the 3 render paths
        //    (fast matrix, OpenGL ES 3.0 FilmGlRenderer, and multi-core CPU fallback)
        val renderMethod = FilmToneEngineRenderCoroutineFingerprint.method
        val insns = renderMethod.implementation!!.instructions.toList()

        data class RenderBranchSite(
            val insertIndex: Int,
            val bitmapReg: Int,
            val thisReg: Int
        )

        val branchSites = mutableListOf<RenderBranchSite>()
        for (i in insns.indices) {
            val insn = insns[i]
            if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                insn is ReferenceInstruction
            ) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.definingClass == "Lcom/zerodev/neofilm/data/film/FilmToneEngine;" &&
                    ref.name == "applyDustAndScratches"
                ) {
                    val bitmapReg = insn.registersUsed[1]
                    val nextIdx = i + 1
                    val nextInsn = insns.getOrNull(nextIdx)
                    if (nextInsn == null || nextInsn.opcode != Opcode.IGET_OBJECT || nextInsn !is TwoRegisterInstruction) {
                        throw PatchException("Unexpected instruction following applyDustAndScratches at index $i")
                    }
                    val fieldRef = (nextInsn as ReferenceInstruction).reference as? FieldReference
                    if (fieldRef?.name != "\$recipe") {
                        throw PatchException("Expected \$recipe read after applyDustAndScratches at index $i, found ${fieldRef?.name}")
                    }
                    branchSites += RenderBranchSite(
                        insertIndex = nextIdx,
                        bitmapReg = bitmapReg,
                        thisReg = nextInsn.registerB
                    )
                }
            }
        }

        if (branchSites.size != 3) {
            throw PatchException("Expected 3 render branches in FilmToneEngine\$applyFilmFilter\$2, found ${branchSites.size}")
        }

        // 3. Inject AnalogImperfectionsEngine.apply(bitmap, $timestamp, $grainSeed) right at each
        //    control-flow merge label (runs whether dust == 0 or dust > 0, and before frame borders).
        for (site in branchSites.asReversed()) {
            val regProvider = renderMethod.getFreeRegisterProvider(
                site.insertIndex,
                2,
                site.bitmapReg,
                site.thisReg
            )
            val tsReg = regProvider.getFreeRegister4Bit()
            val seedReg = regProvider.getFreeRegister4Bit()

            renderMethod.addInstructionsAtControlFlowLabel(
                site.insertIndex,
                """
                    iget-object v$tsReg, v${site.thisReg}, $FILTER_COROUTINE_CLASS->${'$'}timestamp:Ljava/lang/Long;
                    iget v$seedReg, v${site.thisReg}, $FILTER_COROUTINE_CLASS->${'$'}grainSeed:I
                    invoke-static { v${site.bitmapReg}, v$tsReg, v$seedReg }, $ANALOG_ENGINE_CLASS->apply(Landroid/graphics/Bitmap;Ljava/lang/Long;I)V
                """
            )
        }
    }
}
