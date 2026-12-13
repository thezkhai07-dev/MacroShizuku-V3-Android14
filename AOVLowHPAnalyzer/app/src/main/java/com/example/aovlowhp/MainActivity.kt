package com.example.aovlowhp

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.max
import kotlin.math.min

class MainActivity : Activity() {
    private lateinit var preview: ImageView
    private lateinit var report: TextView
    private val requestImage = 501

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(16, 19, 30))
        }
        val title = TextView(this).apply {
            text = "AOV • LOW HP ANALYZER"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "Chọn ảnh chụp màn hình để dò các vùng màu đỏ giống thanh máu. Bản thử nghiệm chỉ phân tích ảnh tĩnh; không điều khiển game."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 16, 0, 16)
        }
        val choose = Button(this).apply {
            text = "CHỌN ẢNH"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
                startActivityForResult(Intent.createChooser(intent, "Chọn ảnh trận đấu"), requestImage)
            }
        }
        preview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.rgb(30, 34, 48))
        }
        report = TextView(this).apply {
            text = "Chưa có ảnh được chọn."
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(0, 16, 0, 0)
        }
        root.addView(title)
        root.addView(info)
        root.addView(choose)
        root.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(report)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestImage || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        val bitmap = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return
        preview.setImageBitmap(bitmap)
        val bars = findRedRegions(bitmap)
        report.text = if (bars.isEmpty()) {
            "Không tìm thấy vùng màu đỏ rõ ràng. Hãy thử ảnh nét hơn."
        } else {
            "Vùng màu đỏ nghi là thanh máu (ước lượng):\n" +
                bars.take(6).mapIndexed { i, bar ->
                    "${i + 1}. Độ dài tương đối: ${(bar * 100).toInt()}%"
                }.joinToString("\n") +
                "\n\nLưu ý: màu đỏ không đủ để xác định chắc chắn tướng địch hoặc HP thật."
        }
    }

    private fun findRedRegions(source: Bitmap): List<Float> {
        val factor = min(1f, 900f / max(source.width, source.height))
        val bmp = if (factor < 1f) Bitmap.createScaledBitmap(
            source, (source.width * factor).toInt().coerceAtLeast(1),
            (source.height * factor).toInt().coerceAtLeast(1), true
        ) else source
        val w = bmp.width
        val h = bmp.height
        val results = mutableListOf<Float>()
        val stride = max(1, w / 450)
        for (y in 0 until h step 3) {
            var run = 0
            var best = 0
            for (x in 0 until w step stride) {
                val c = bmp.getPixel(x, y)
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                if (r > 120 && r > g * 1.4 && r > b * 1.25 && g < 155) {
                    run++
                    best = max(best, run)
                } else run = 0
            }
            val fraction = (best * stride.toFloat() / w).coerceIn(0f, 1f)
            if (fraction in 0.025f..0.35f) results.add(fraction)
        }
        return results.sorted()
    }
}
