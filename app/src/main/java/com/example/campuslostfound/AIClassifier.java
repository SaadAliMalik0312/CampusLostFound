package com.example.campuslostfound;

import android.content.Context;
import android.graphics.Bitmap;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class AIClassifier {

    private Interpreter interpreter;

    private final String[] labels = {
            "Bags",
            "Books",
            "Keys",
            "Mobile",
            "Wallet"
    };

    public AIClassifier(Context context) throws IOException {

        MappedByteBuffer model = loadModel(context);

        interpreter = new Interpreter(model);
    }

    private MappedByteBuffer loadModel(Context context)
            throws IOException {

        FileInputStream inputStream = new FileInputStream(
                context.getAssets().openFd(
                        "campus_lost_found_model.tflite"
                ).getFileDescriptor()
        );

        FileChannel fileChannel = inputStream.getChannel();

        long startOffset = context.getAssets()
                .openFd("campus_lost_found_model.tflite")
                .getStartOffset();

        long declaredLength = context.getAssets()
                .openFd("campus_lost_found_model.tflite")
                .getDeclaredLength();

        return fileChannel.map(
                FileChannel.MapMode.READ_ONLY,
                startOffset,
                declaredLength
        );
    }

    public String classify(Bitmap bitmap) {

        Bitmap resized = Bitmap.createScaledBitmap(
                bitmap, 128, 128, true
        );

        ByteBuffer inputBuffer = ByteBuffer.allocateDirect(
                1 * 128 * 128 * 3 * 4
        );

        inputBuffer.order(ByteOrder.nativeOrder());

        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {

                int pixel = resized.getPixel(x, y);

                inputBuffer.putFloat(
                        ((pixel >> 16) & 0xFF)
                );

                inputBuffer.putFloat(
                        ((pixel >> 8) & 0xFF)
                );

                inputBuffer.putFloat(
                        (pixel & 0xFF)
                );
            }
        }

        inputBuffer.rewind();

        float[][] output = new float[1][5];

        interpreter.run(inputBuffer, output);

        int bestIndex = 0;

        for (int i = 1; i < 5; i++) {
            if (output[0][i] > output[0][bestIndex]) {
                bestIndex = i;
            }
        }

        return labels[bestIndex];
    }

    public void close() {
        if (interpreter != null) {
            interpreter.close();
        }
    }
}

