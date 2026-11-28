package dev.filmcraft.patches.neofilm.colorlab

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import dev.filmcraft.patches.neofilm.shared.featureDependencies
import dev.filmcraft.patches.neofilm.shared.featureCompatibility
import dev.filmcraft.patches.neofilm.settings.filmcraftSettingsPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigInt
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigString
import dev.filmcraft.patches.shared.Constants

@Suppress("unused")
val colorLabPatch = patch(
    name = "FilmCraft Color Lab",
    description = "Adds five original film stocks to Camera and Darkroom, with Color Lab controls and three recipe slots in FilmCraft Settings.",
    default = false,
) {
    compatibleWith(featureCompatibility)
    dependsOn(*featureDependencies(filmcraftSettingsPatch))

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
        installNativeColorLab()
        setFilmCraftConfigBoolean("isColorLabPatchInstalled", true)
        setFilmCraftConfigString("defaultColorLabLook", look ?: "OFF")
        setFilmCraftConfigInt("defaultColorLabStrength", strength ?: 75)
    }
}
