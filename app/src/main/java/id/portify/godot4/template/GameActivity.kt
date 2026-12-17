package id.portify.godot4.template

import org.godotengine.godot.GodotActivity
import java.io.File

class GameActivity : GodotActivity() {
    override fun getCommandLine(): MutableList<String> {
        val args = ArrayList(super.getCommandLine())
        val fallback = File(getExternalFilesDir(null) ?: filesDir, "game/main.pck").absolutePath
        val pckPath = intent?.getStringExtra("pck_path")?.takeIf { it.isNotBlank() } ?: fallback
        args.add("--main-pack")
        args.add(pckPath)
        args.add("--rendering-driver")
        args.add("opengl3")
        return args
    }
}
