package com.example.leafdoctor.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

data class Prediction(val label: String, val confidence: Float, val isDemo: Boolean)

class LeafClassifier(context: Context) {

    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()
    private val inputSize = 224

    var loadError: String? = null
        private set

    val hasModel: Boolean get() = interpreter != null && labels.isNotEmpty()

    init {
        try {
            val fd = context.assets.openFd("plant_model.tflite")
            val channel = FileInputStream(fd.fileDescriptor).channel
            val buffer = channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
            interpreter = Interpreter(buffer)
            labels = context.assets.open("labels.txt").bufferedReader().readLines().filter { it.isNotBlank() }
        } catch (e: Throwable) {
            interpreter = null
            labels = emptyList()
            val files = try {
                context.assets.list("")?.joinToString() ?: "none"
            } catch (x: Exception) {
                "?"
            }
            loadError = (e.message ?: e.javaClass.simpleName).take(220) + " | assets: " + files
        }
    }

    fun classify(bitmap: Bitmap): Prediction {
        val itp = interpreter
        if (itp != null && labels.isNotEmpty()) {
            val scaled = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
            val input = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3).order(ByteOrder.nativeOrder())
            val px = IntArray(inputSize * inputSize)
            scaled.getPixels(px, 0, inputSize, 0, 0, inputSize, inputSize)
            for (p in px) {
                input.putFloat(((p shr 16) and 0xFF).toFloat())
                input.putFloat(((p shr 8) and 0xFF).toFloat())
                input.putFloat((p and 0xFF).toFloat())
            }
            input.rewind()
            val output = Array(1) { FloatArray(labels.size) }
            itp.run(input, output)
            val probs = output[0]
            var best = 0
            for (i in probs.indices) if (probs[i] > probs[best]) best = i
            return Prediction(labels[best], probs[best], false)
        }
        return demoClassify(bitmap)
    }

    private fun demoClassify(bm: Bitmap): Prediction {
        val size = 128
        val s = Bitmap.createScaledBitmap(bm, size, size, true)
        val px = IntArray(size * size)
        s.getPixels(px, 0, size, 0, 0, size, size)
        val hsv = FloatArray(3)
        var green = 0
        var brown = 0
        var yellow = 0
        for (p in px) {
            Color.colorToHSV(p, hsv)
            val h = hsv[0]; val sat = hsv[1]; val v = hsv[2]
            when {
                sat > 0.25f && v > 0.2f && h in 70f..160f -> green++
                sat > 0.35f && v in 0.15f..0.7f && h in 10f..45f -> brown++
                sat > 0.4f && v > 0.6f && h in 45f..68f -> yellow++
            }
        }
        val leaf = green + brown + yellow
        if (leaf < px.size * 0.05f) return Prediction("demo_unclear", 0.3f, true)
        val brownR = brown.toFloat() / leaf
        val yellowR = yellow.toFloat() / leaf
        val greenR = green.toFloat() / leaf
        return when {
            brownR > 0.15f -> Prediction("demo_spots", (0.5f + brownR).coerceAtMost(0.9f), true)
            yellowR > 0.25f -> Prediction("demo_yellowing", (0.5f + yellowR).coerceAtMost(0.9f), true)
            else -> Prediction("demo_healthy", (0.55f + greenR * 0.35f).coerceAtMost(0.9f), true)
        }
    }
}
