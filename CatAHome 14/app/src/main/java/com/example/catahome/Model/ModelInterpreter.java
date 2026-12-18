package com.example.catahome.Model;

import org.tensorflow.lite.Interpreter;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import  java.nio.ByteOrder;

public class ModelInterpreter {

    private Interpreter tflite;

    public void loadModel(AssetManager assetManager) throws IOException {
        tflite = new Interpreter(loadModelFile(assetManager));
    }

    private MappedByteBuffer loadModelFile(AssetManager assetManager) throws IOException {
        AssetFileDescriptor fileDescriptor = assetManager.openFd("mobilenet_v2_1_0_224_quantized.tflite");
        FileInputStream inputStream = fileDescriptor.createInputStream();
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    public float[][] classifyImage(Bitmap bitmap) {
        ByteBuffer inputBuffer = preprocessImage(bitmap);

        float[][] output = new float[1][1001];

        tflite.run(inputBuffer, output);

        return output;
    }

    private ByteBuffer preprocessImage(Bitmap bitmap) {
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true);
        ByteBuffer inputBuffer = ByteBuffer.allocateDirect(4 * 224 * 224 * 3);
        inputBuffer.order(ByteOrder.nativeOrder());

        for (int i = 0; i < 224; i++) {
            for (int j = 0; j < 224; j++) {
                int pixelValue = resizedBitmap.getPixel(i, j);
                float r = ((pixelValue >> 16) & 0xFF) / 255.0f;
                float g = ((pixelValue >> 8) & 0xFF) / 255.0f;
                float b = (pixelValue & 0xFF) / 255.0f;
                inputBuffer.putFloat(r);
                inputBuffer.putFloat(g);
                inputBuffer.putFloat(b);
            }
        }

        return inputBuffer;
    }

    public void close() {
        if (tflite !=null) {
            tflite.close();
        }
    }
}
