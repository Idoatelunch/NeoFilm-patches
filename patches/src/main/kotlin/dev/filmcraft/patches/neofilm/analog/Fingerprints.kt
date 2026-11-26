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
