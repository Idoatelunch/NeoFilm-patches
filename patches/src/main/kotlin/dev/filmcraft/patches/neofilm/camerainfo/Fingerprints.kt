package dev.filmcraft.patches.neofilm.camerainfo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

internal object SettingsAboutCardFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$SettingsGroupCard"),
        resourceLiteral(ResourceType.STRING, "settings_permissions_title"),
        resourceLiteral(ResourceType.STRING, "settings_version_title"),
        resourceLiteral(ResourceType.STRING, "settings_version_template")
    )
)
