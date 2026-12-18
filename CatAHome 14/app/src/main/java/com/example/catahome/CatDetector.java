package com.example.catahome;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.util.Log;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Arrays;

public class CatDetector {
    private static final String TAG = "CatDetector";
    private static final int IMAGE_SIZE = 224; // Model input size
    private static final float CAT_PROBABILITY_THRESHOLD = 0.6f; // Threshold for "cat" detection
    private Interpreter tflite;

    /**
     * Constructor for the CatDetector class. Loads the TFLite model.
     *
     * @param modelPath    The path to the TFLite model file in the assets directory.
     * @param assetManager The AssetManager for accessing the app's assets.
     * @throws IOException If the model file cannot be loaded.
     */
    public CatDetector(String modelPath, AssetManager assetManager) throws IOException {
        MappedByteBuffer tfliteModel = loadModelFile(assetManager, modelPath);
        tflite = new Interpreter(tfliteModel);
        Log.d(TAG, "Model loaded successfully: " + modelPath);
    }

    /**
     * Loads the TFLite model file as a MappedByteBuffer.
     *
     * @param assetManager The AssetManager for accessing the app's assets.
     * @param modelPath    The path to the TFLite model file.
     * @return The MappedByteBuffer containing the model.
     * @throws IOException If the model file cannot be loaded.
     */
    private MappedByteBuffer loadModelFile(AssetManager assetManager, String modelPath) throws IOException {
        try (FileInputStream fileInputStream = new FileInputStream(assetManager.openFd(modelPath).getFileDescriptor())) {
            FileChannel fileChannel = fileInputStream.getChannel();
            long startOffset = assetManager.openFd(modelPath).getStartOffset();
            long declaredLength = assetManager.openFd(modelPath).getDeclaredLength();
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        }
    }

    /**
     * Detects whether the input Bitmap contains a cat.
     *
     * @param bitmap The input Bitmap to analyze.
     * @return True if a cat is detected, false otherwise.
     */

    public boolean detectCat(Bitmap bitmap) {
        if (bitmap == null) {
            Log.e(TAG, "Bitmap is null.");
            return false;
        }

        try {
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, IMAGE_SIZE, IMAGE_SIZE, true);

            TensorImage tensorImage = new TensorImage(DataType.FLOAT32);
            tensorImage.load(resizedBitmap);

            // Uncomment if normalization is necessary
        /*
        float[] pixelValues = tensorImage.getBuffer().asFloatBuffer().array();
        for (int i = 0; i < pixelValues.length; i++) {
            pixelValues[i] /= 255.0f;
        }
        */

            TensorBuffer probabilityBuffer = TensorBuffer.createFixedSize(new int[]{1, 2}, DataType.FLOAT32);
            tflite.run(tensorImage.getBuffer(), probabilityBuffer.getBuffer().rewind());

            float[] probabilities = probabilityBuffer.getFloatArray();
            Log.d(TAG, "Model output probabilities: " + Arrays.toString(probabilities));

            // Verify the index for "cat" (update if necessary)
            int catIndex = 1;
            float catProbability = probabilities[catIndex];
            Log.d(TAG, "Cat probability: " + catProbability);

            if (catProbability > CAT_PROBABILITY_THRESHOLD) {
                Log.d(TAG, "Photo accepted as cat with probability: " + catProbability);
                return true;
            } else {
                Log.d(TAG, "Photo rejected with probability: " + catProbability);
                return false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error during model inference: " + e.getMessage(), e);
            return false;
        }
    }


    /**
     * Releases resources used by the TFLite Interpreter.
     */
    public void close() {
        if (tflite != null) {
            tflite.close();
            tflite = null;
            Log.d(TAG, "TFLite Interpreter closed.");
        }
    }
}
