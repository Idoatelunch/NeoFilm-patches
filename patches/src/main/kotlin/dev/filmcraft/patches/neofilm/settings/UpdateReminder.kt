package dev.filmcraft.patches.neofilm.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOK = "Ldev/filmcraft/extension/neofilm/UpdateReminder;"

internal fun installUpdateReminder() {
    val coroutine = mutableClassDefBy("Lcom/zerodev/neofilm/data/update/AppUpdateService\$checkForUpdatesIfNeeded\$1;")
    val method = coroutine.methods.single { it.name == "invokeSuspend" && it.parameterTypes == listOf("Ljava/lang/Object;") }
    val code = method.implementation!!.instructions.toList()
    val snooze = code.indices.single { (code[it] as? WideLiteralInstruction)?.wideLiteral == 86_400_000L }
    val key = code.indices.single {
        val ref = (code[it] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Lcom/zerodev/neofilm/data/update/AvailableAppUpdate;" &&
            ref.name == "getDismissKey" && ref.parameterTypes.isEmpty()
    }
    require(key < snooze) { "Unexpected automatic update dismissal check" }
    val update = code[key].registersUsed.single()
    val interval = (code[snooze] as OneRegisterInstruction).registerA
    method.addInstructions(snooze + 1, """
        invoke-static {}, $HOOK->interval()J
        move-result-wide v$interval
    """)
    method.addInstructions(key, "invoke-static/range {v$update .. v$update}, $HOOK->observe(Ljava/lang/Object;)V")
    method.addInstructions(0, "invoke-static {}, $HOOK->clear()V")
}
