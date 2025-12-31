package com.example.inventra;

import androidx.camera.core.ImageProxy;

import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;

import java.nio.ByteBuffer;

public class QRAnalyzer {

    public interface Listener {
        void onResult(String text);
    }

    public static void analyze(ImageProxy image, Listener listener) {
        try {
            ByteBuffer buffer = image.getPlanes()[0].getBuffer();
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);

            int w = image.getWidth();
            int h = image.getHeight();

            PlanarYUVLuminanceSource source =
                    new PlanarYUVLuminanceSource(
                            bytes, w, h, 0, 0, w, h, false);

            BinaryBitmap bitmap =
                    new BinaryBitmap(new HybridBinarizer(source));

            Result result = new MultiFormatReader().decode(bitmap);
            listener.onResult(result.getText());

        } catch (Exception ignored) {
        } finally {
            image.close();
        }
    }
}
