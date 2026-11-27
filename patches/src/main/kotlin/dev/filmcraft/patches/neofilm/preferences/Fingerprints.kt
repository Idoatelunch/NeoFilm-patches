package dev.filmcraft.patches.neofilm.preferences

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object CameraManagerInitFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/camera/CameraManagerImpl;",
    name = "<init>",
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT,
            definingClass = "this",
            name = "targetZoomRatio",
            type = "F"
        )
    )
)

internal object CameraManagerSetZoomRatioFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/camera/CameraManagerImpl;",
    name = "setZoomRatio",
    isStatic = false,
    returnType = "V",
    parameters = listOf("F")
)

internal object CameraManagerSetFlashEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/camera/CameraManagerImpl;",
    name = "setFlashEnabled",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Z")
)

internal object CameraViewModelInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.contains("Lcom/zerodev/neofilm/data/camera/CameraManager;") &&
            method.parameterTypes.contains("Lcom/zerodev/neofilm/data/settings/SettingsRepository;")
    },
    filters = listOf(
        string("cameraManager"),
        string("settingsRepository"),
        string("android.permission.CAMERA")
    )
)

internal object CameraUiStateToStringFingerprint : Fingerprint(
    name = "toString",
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string(", isFlashEnabled="),
        string(", zoomRatio=")
    )
)

internal object ResetAllSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/settings/SettingsRepositoryImpl\$resetAllSettings\$2;",
    name = "invokeSuspend",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)
