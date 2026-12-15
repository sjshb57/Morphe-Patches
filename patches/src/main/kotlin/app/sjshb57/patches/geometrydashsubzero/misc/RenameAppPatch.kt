package app.sjshb57.patches.geometrydashsubzero.misc

import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val renameAppPatch = patch(
    name = "Rename App",
    description = "Renames the app to 几何冲刺 零度.",
    default = true
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO)
    category("Misc")

    execute {
        var renamed = false
        listDecodableFiles("res/values*/strings.xml").forEach { path ->
            resourceXml(path).use { strings ->
                strings.root.children("string").filter {
                    it.attribute("name") == "app_name"
                }.forEach { string ->
                    check(string.children.isEmpty()) { "Unexpected styled app_name: $path" }
                    string.text = "几何冲刺 零度"
                    if (path == "res/values/strings.xml") renamed = true
                }
            }
        }
        check(renamed) { "Missing default app_name resource" }
    }
}
