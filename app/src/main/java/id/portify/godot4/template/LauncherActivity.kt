package id.portify.godot4.template

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File
import java.io.FileOutputStream

class LauncherActivity : Activity() {
    private val pickPackCode = 1001
    private lateinit var statusText: TextView

    private fun gameDir(): File = File(getExternalFilesDir(null) ?: filesDir, "game")
    private fun findPck(): File? = gameDir().walkTopDown().firstOrNull {
        it.isFile && it.extension.equals("pck", ignoreCase = true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val existing = findPck()
        if (existing != null) {
            launchGame(existing)
            return
        }

        statusText = TextView(this).apply {
            text = "Pilih file I_need_a_Secretary.pck atau .zip"
            setPadding(48, 64, 48, 32)
        }
        val btn = Button(this).apply {
            text = "Pilih File PCK / ZIP"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(intent, pickPackCode)
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(statusText)
            addView(btn)
        })
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri: Uri = data?.data ?: return
        if (requestCode != pickPackCode || resultCode != RESULT_OK) return

        statusText.text = "Menyalin / mengimpor file game..."
        Thread {
            try {
                val dest = gameDir().apply { mkdirs() }
                val name = uri.lastPathSegment.orEmpty().lowercase()
                if (name.endsWith(".zip")) {
                    SafPackImporter.importZipAtomic(this, uri, dest, expectedShellType = "godot4-decoupled")
                } else {
                    val out = File(dest, "main.pck")
                    contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(out).use { output -> input.copyTo(output, 65536) }
                    } ?: error("Tidak bisa membuka file terpilih")
                }
                val pck = findPck() ?: error("File .pck tidak ditemukan setelah impor")
                runOnUiThread { launchGame(pck) }
            } catch (t: Throwable) {
                runOnUiThread { statusText.text = "Gagal impor: ${t.message}" }
            }
        }.start()
    }

    private fun launchGame(pck: File) {
        startActivity(Intent(this, GameActivity::class.java).putExtra("pck_path", pck.absolutePath))
        finish()
    }
}
