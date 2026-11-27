package dev.filmcraft.patches.neofilm.colorlab

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import dev.filmcraft.patches.neofilm.export.SetSelectedFilmIdFingerprint
import dev.filmcraft.patches.neofilm.settings.filmcraftSettingsPatch
import dev.filmcraft.patches.neofilm.shared.renderEffectsPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigInt
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigString
import dev.filmcraft.patches.shared.Constants

@Suppress("unused")
val colorLabPatch = patch(
    name = "FilmCraft Color Lab",
    description = "Adds original film looks, color controls, and three saved recipes in FilmCraft Settings.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(filmcraftSettingsPatch, renderEffectsPatch)

    val looks = mapOf(
        "Off" to "OFF",
        "Amber Dusk" to "AMBER_DUSK",
        "Rain Glass" to "RAIN_GLASS",
        "Soft Jade" to "SOFT_JADE",
        "Dune Print" to "DUNE_PRINT",
        "Silver Salt" to "SILVER_SALT",
    )
    val look by stringOption(
        key = "colorLabLook",
        default = "OFF",
        values = looks,
        title = "Initial film look",
        validator = { it in looks.values },
    )
    val strength by intOption(
        key = "colorLabStrength",
        default = 75,
        title = "Initial look strength (%)",
        validator = { it != null && it in 0..100 },
    )

    execute {
        SetSelectedFilmIdFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, Ldev/filmcraft/extension/neofilm/NeoFilmPrefs;->onNativeFilmSelected(Ljava/lang/String;)V"
        )
        setFilmCraftConfigBoolean("isColorLabPatchInstalled", true)
        setFilmCraftConfigString("defaultColorLabLook", look ?: "OFF")
        setFilmCraftConfigInt("defaultColorLabStrength", strength ?: 75)
    }
}
