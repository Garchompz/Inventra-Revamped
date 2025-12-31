package com.example.inventra;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.*;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.RGBLuminanceSource;

import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QrFragment extends Fragment {

    private static final int CAMERA_REQ = 10;
    private static final int PICK_IMAGE = 11;

    PreviewView previewView;
    MaterialCardView btnUploadQR;
    TextView txtInfo;

    ExecutorService executor = Executors.newSingleThreadExecutor();
    boolean scanned = false;

    FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_qr, container, false);

        previewView = v.findViewById(R.id.previewView);
        btnUploadQR = v.findViewById(R.id.btnUploadQR);
        txtInfo = v.findViewById(R.id.txtInfo);

        db = FirebaseFirestore.getInstance();

        btnUploadQR.setOnClickListener(x -> openGallery());

        if (ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {

            startCamera();
        } else {
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_REQ
            );
        }

        return v;
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        if (requestCode == CAMERA_REQ &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startCamera();
        }
    }

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(requireContext());

        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis analysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                analysis.setAnalyzer(executor, image -> {
                    if (!scanned) scanFromCamera(image);
                    else image.close();
                });

                provider.unbindAll();
                provider.bindToLifecycle(
                        this,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void scanFromCamera(ImageProxy image) {
        try {
            ByteBuffer buffer = image.getPlanes()[0].getBuffer();
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);

            int w = image.getWidth();
            int h = image.getHeight();

            BinaryBitmap bitmap = new BinaryBitmap(
                    new HybridBinarizer(
                            new PlanarYUVLuminanceSource(
                                    bytes, w, h, 0, 0, w, h, false)));

            Result result = new MultiFormatReader().decode(bitmap);
            handleResult(result.getText());

        } catch (Exception ignored) {
        } finally {
            image.close();
        }
    }

    private void handleResult(String itemId) {

        scanned = true;

        if (itemId == null) {
            showNotFound();
            scanned = false;
            return;
        }

        final String finalItemId = itemId.trim();

        db.collection("items")
                .document(finalItemId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) {
                        showNotFound();
                        scanned = false;
                        return;
                    }

                    Intent i = new Intent(getContext(), ItemDetailActivity.class);
                    i.putExtra("ITEM_ID", finalItemId);
                    startActivity(i);
                });
    }

    private void openGallery() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        startActivityForResult(i, PICK_IMAGE);
    }

    @Override
    public void onActivityResult(int r, int c, @Nullable Intent d) {
        super.onActivityResult(r, c, d);

        if (r == PICK_IMAGE && c == Activity.RESULT_OK && d != null) {
            scanFromImage(d.getData());
        }
    }

    private void scanFromImage(Uri uri) {
        try {
            Bitmap bmp = MediaStore.Images.Media.getBitmap(
                    requireActivity().getContentResolver(), uri);

            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int[] pixels = new int[w * h];
            bmp.getPixels(pixels, 0, w, 0, 0, w, h);

            BinaryBitmap bitmap = new BinaryBitmap(
                    new HybridBinarizer(
                            new RGBLuminanceSource(w, h, pixels)));

            Result result = new MultiFormatReader().decode(bitmap);
            handleResult(result.getText());

        } catch (Exception e) {
            showNotFound();
        }
    }

    private void showNotFound() {
        requireActivity().runOnUiThread(() ->
                txtInfo.setText("Item tidak ditemukan"));
    }
}
