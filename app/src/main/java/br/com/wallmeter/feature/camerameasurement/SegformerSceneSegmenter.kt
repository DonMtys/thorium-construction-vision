package br.com.wallmeter.feature.camerameasurement

import android.content.Context
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import java.nio.FloatBuffer

class SegformerSceneSegmenter(context: Context) : AutoCloseable {
    companion object {
        private const val MODEL_NAME = "segformer_b0_ade20k_quantized.onnx"
        private const val INPUT_SIZE = 512
        private val MEAN = floatArrayOf(0.485f, 0.456f, 0.406f)
        private val STD = floatArrayOf(0.229f, 0.224f, 0.225f)
    }

    private val environment = OrtEnvironment.getEnvironment()
    private val session: OrtSession = context.assets.open(MODEL_NAME).use { stream ->
        val bytes = stream.readBytes()
        environment.createSession(bytes, OrtSession.SessionOptions().apply {
            setIntraOpNumThreads(2)
            setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
        })
    }

    fun segment(frameRgba: Mat, timestampMillis: Long = System.currentTimeMillis()): SceneSegmentationResult {
        val resized = Mat()
        val rgb = Mat()
        try {
            Imgproc.resize(frameRgba, resized, Size(INPUT_SIZE.toDouble(), INPUT_SIZE.toDouble()))
            Imgproc.cvtColor(resized, rgb, Imgproc.COLOR_RGBA2RGB)
            val input = preprocess(rgb)
            OnnxTensor.createTensor(environment, FloatBuffer.wrap(input), longArrayOf(1, 3, INPUT_SIZE.toLong(), INPUT_SIZE.toLong())).use { tensor ->
                session.run(mapOf(session.inputNames.first() to tensor)).use { output ->
                    @Suppress("UNCHECKED_CAST")
                    val logits = output[0].value as Array<Array<Array<FloatArray>>>
                    val classes = logits[0]
                    val outputHeight = classes[0].size
                    val outputWidth = classes[0][0].size
                    val labels = ByteArray(outputWidth * outputHeight)
                    val detected = mutableSetOf<SceneClass>()
                    for (y in 0 until outputHeight) {
                        for (x in 0 until outputWidth) {
                            var bestClass = 0
                            var bestScore = Float.NEGATIVE_INFINITY
                            for (classIndex in classes.indices) {
                                val score = classes[classIndex][y][x]
                                if (score > bestScore) {
                                    bestScore = score
                                    bestClass = classIndex
                                }
                            }
                            labels[y * outputWidth + x] = bestClass.toByte()
                        }
                    }
                    SceneClass.entries.filterTo(detected) { sceneClass -> labels.any { (it.toInt() and 0xFF) == sceneClass.ade20kId } }
                    return SceneSegmentationResult(
                        labels = labels,
                        maskWidth = outputWidth,
                        maskHeight = outputHeight,
                        frameWidth = frameRgba.cols(),
                        frameHeight = frameRgba.rows(),
                        suggestedWallQuad = WallMaskGeometry.suggestQuad(labels, outputWidth, outputHeight, frameRgba.cols(), frameRgba.rows()),
                        wallCoverage = WallMaskGeometry.coverage(labels),
                        detectedClasses = detected,
                        timestampMillis = timestampMillis,
                    )
                }
            }
        } finally {
            resized.release()
            rgb.release()
        }
    }

    private fun preprocess(rgb: Mat): FloatArray {
        val pixels = ByteArray(INPUT_SIZE * INPUT_SIZE * 3)
        rgb.get(0, 0, pixels)
        val plane = INPUT_SIZE * INPUT_SIZE
        val output = FloatArray(plane * 3)
        for (pixel in 0 until plane) {
            for (channel in 0..2) {
                val value = (pixels[pixel * 3 + channel].toInt() and 0xFF) / 255f
                output[channel * plane + pixel] = (value - MEAN[channel]) / STD[channel]
            }
        }
        return output
    }

    override fun close() {
        session.close()
    }
}
