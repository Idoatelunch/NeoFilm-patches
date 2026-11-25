package dev.filmcraft.patches.neofilm.analog

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object FilmToneEngineRenderCoroutineFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/film/FilmToneEngine\$applyFilmFilter\$2;",
    name = "invokeSuspend",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/zerodev/neofilm/data/film/FilmToneEngine;",
            name = "applyDustAndScratches",
            parameters = listOf("Landroid/graphics/Bitmap;", "I", "J"),
            returnType = "V"
        )
    )
)

internal object AnalogIntensityGetterFingerprint : Fingerprint(
    definingClass = "Ldev/filmcraft/extension/neofilm/AnalogImperfectionsEngine;",
    name = "getIntensity",
    isStatic = true,
    returnType = "I",
    parameters = emptyList()
)

internal object AnalogColorDriftGetterFingerprint : Fingerprint(
    definingClass = "Ldev/filmcraft/extension/neofilm/AnalogImperfectionsEngine;",
    name = "isColorDriftEnabled",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList()
)

internal object AnalogOrganicDustGetterFingerprint : Fingerprint(
    definingClass = "Ldev/filmcraft/extension/neofilm/AnalogImperfectionsEngine;",
    name = "isOrganicDustEnabled",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList()
)

internal object AnalogEdgePatinaGetterFingerprint : Fingerprint(
    definingClass = "Ldev/filmcraft/extension/neofilm/AnalogImperfectionsEngine;",
    name = "isEdgePatinaEnabled",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList()
)

internal object AnalogOpticalVignetteGetterFingerprint : Fingerprint(
    definingClass = "Ldev/filmcraft/extension/neofilm/AnalogImperfectionsEngine;",
    name = "isOpticalVignetteEnabled",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList()
)

internal object AnalogRandomizeGetterFingerprint : Fingerprint(
    definingClass = "Ldev/filmcraft/extension/neofilm/AnalogImperfectionsEngine;",
    name = "isRandomizeEveryRender",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList()
)
