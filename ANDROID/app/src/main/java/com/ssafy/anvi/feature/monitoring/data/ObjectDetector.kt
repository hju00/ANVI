package com.ssafy.anvi.feature.monitoring.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * YOLOv8 LiteRT(TFLite) 추론을 담당하는 안드로이드 순수 엔진 클래스
 * 멘토 제공 .litert 배포 파일 전용
 */
class ObjectDetector(
    private val context: Context,
    private val modelPath: String = "yolo26n_int8.litert", 
) {
    private var interpreter: Interpreter? = null

    init {
        setup()
    }

    private fun loadModelFile(context: Context, modelPath: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelPath)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        return inputStream.channel.map(
            FileChannel.MapMode.READ_ONLY, 
            fileDescriptor.startOffset, 
            fileDescriptor.declaredLength
        )
    }

    private fun setup() {
        try {
            val model: MappedByteBuffer = loadModelFile(context, modelPath)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(model, options)

            // 모델의 입출력 텐서 정보 로그 출력
            interpreter?.let {
                val inputTensor = it.getInputTensor(0)
                val outputTensor = it.getOutputTensor(0)
                Log.d("ObjectDetector", "Input Tensor: name=${inputTensor.name()}, shape=${inputTensor.shape().contentToString()}, dataType=${inputTensor.dataType()}")
                Log.d("ObjectDetector", "Output Tensor: name=${outputTensor.name()}, shape=${outputTensor.shape().contentToString()}, dataType=${outputTensor.dataType()}")
            }
            
            Log.d("ObjectDetector", "YOLO engine setup successful")
        } catch (e: Exception) {
            Log.e("ObjectDetector", "YOLO engine setup failed: ${e.message}")
        }
    }

    fun detect(bitmap: Bitmap) {
        if (interpreter == null) return

        // 1. 순수 안드로이드 리사이징
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 640, 640, true)
        
        // 2. 640x640x3 크기에 맞는 INT8 바이트 버퍼 생성
        val byteBuffer = ByteBuffer.allocateDirect(1 * 640 * 640 * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(640 * 640)
        resizedBitmap.getPixels(intValues, 0, 640, 0, 0, 640, 640)

        // 3. 비트맵 픽셀을 RGB Byte 배열로 주입
        for (pixel in intValues) {
            byteBuffer.put(((pixel shr 16) and 0xFF).toByte()) // R
            byteBuffer.put(((pixel shr 8) and 0xFF).toByte())  // G
            byteBuffer.put((pixel and 0xFF).toByte())          // B
        }

        // TODO: 출력 버퍼를 Output Tensor 형태에 맞게 정의하고 run 호출
        // interpreter?.run(byteBuffer, outputBuffer)
    }

    fun close() {
        interpreter?.close()
        interpreter = null
    }
}
