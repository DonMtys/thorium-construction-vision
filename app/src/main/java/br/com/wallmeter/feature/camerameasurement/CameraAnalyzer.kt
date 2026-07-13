package br.com.wallmeter.feature.camerameasurement

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc
import java.util.concurrent.atomic.AtomicBoolean

class CameraAnalyzer(
    private val detector: ArucoDetector,
    private val sceneSegmenter: SegformerSceneSegmenter,
    private val onDetection: (MarkerDetectionResult?, Long) -> Unit,
    private val onSegmentation: (SceneSegmentationResult) -> Unit,
    private val onError: (Throwable) -> Unit,
    private val minimumIntervalMillis: Long = 125L,
    private val segmentationIntervalMillis: Long = 1_500L,
) : ImageAnalysis.Analyzer {
    private val processing = AtomicBoolean(false)
    @Volatile private var lastAnalyzedMillis = 0L
    @Volatile private var lastSegmentationMillis = 0L

    override fun analyze(image: ImageProxy) {
        val now = System.currentTimeMillis()
        if (now - lastAnalyzedMillis < minimumIntervalMillis || !processing.compareAndSet(false, true)) {
            image.close()
            return
        }
        lastAnalyzedMillis = now
        try {
            val rgba = image.toRgbaMat()
            val rotated = rotate(rgba, image.imageInfo.rotationDegrees)
            try {
                onDetection(detector.detect(rotated, now), now)
                if (now - lastSegmentationMillis >= segmentationIntervalMillis) {
                    lastSegmentationMillis = now
                    onSegmentation(sceneSegmenter.segment(rotated, now))
                }
            } finally {
                if (rotated !== rgba) rotated.release()
                rgba.release()
            }
        } catch (error: Throwable) {
            onError(error)
        } finally {
            processing.set(false)
            image.close()
        }
    }

    private fun ImageProxy.toRgbaMat(): Mat {
        val yPlane = planes[0]
        val uPlane = planes[1]
        val vPlane = planes[2]
        val nv21 = ByteArray(width * height * 3 / 2)
        copyPlane(yPlane, width, height, nv21, 0, 1)
        copyPlane(vPlane, width / 2, height / 2, nv21, width * height, 2)
        copyPlane(uPlane, width / 2, height / 2, nv21, width * height + 1, 2)
        val yuv = Mat(height + height / 2, width, CvType.CV_8UC1)
        val rgba = Mat()
        try {
            yuv.put(0, 0, nv21)
            Imgproc.cvtColor(yuv, rgba, Imgproc.COLOR_YUV2RGBA_NV21)
            return rgba
        } finally {
            yuv.release()
        }
    }

    private fun copyPlane(plane: ImageProxy.PlaneProxy, planeWidth: Int, planeHeight: Int, output: ByteArray, start: Int, step: Int) {
        val buffer = plane.buffer.duplicate()
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride
        var target = start
        for (row in 0 until planeHeight) {
            for (column in 0 until planeWidth) {
                output[target] = buffer.get(row * rowStride + column * pixelStride)
                target += step
            }
        }
    }

    private fun rotate(source: Mat, degrees: Int): Mat {
        if (degrees == 0) return source
        val destination = Mat()
        val code = when (degrees) {
            90 -> Core.ROTATE_90_CLOCKWISE
            180 -> Core.ROTATE_180
            270 -> Core.ROTATE_90_COUNTERCLOCKWISE
            else -> return source
        }
        Core.rotate(source, destination, code)
        return destination
    }
}
