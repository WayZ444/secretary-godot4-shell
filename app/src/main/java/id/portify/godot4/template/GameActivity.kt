package id.portify.godot4.template

import org.godotengine.godot.GodotActivity

class GameActivity : GodotActivity() {
    override fun getCommandLine(): MutableList<String> {
        val args = super.getCommandLine()
        val pckPath = intent?.getStringExtra("pck_path")
        if (!pckPath.isNullOrBlank()) {
            args.add("--main-pack")
            args.add(pckPath)
        }
        return args
    }
}
