package com.my.first.facerecognation.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.common.util.concurrent.ListenableFuture;
import com.my.first.facerecognation.databinding.FragmentCameraBinding;
import com.my.first.facerecognation.db.EmotionRepository;
import com.my.first.facerecognation.ml.EmotionDetector;
import com.my.first.facerecognation.ml.FaceDetectorProcessor;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CameraFragment extends Fragment {
    private static final String TAG = "CameraFragment";
    private static final int PERMISSION_REQUESTS = 1;

    private FragmentCameraBinding binding;
    private FaceDetectorProcessor faceDetectorProcessor;
    private EmotionDetector emotionDetector;
    private ExecutorService cameraExecutor;
    private ImageAnalysis imageAnalysis;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCameraBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EmotionRepository repository = new EmotionRepository(requireActivity().getApplication());
        try {
            emotionDetector = new EmotionDetector(requireContext());
        } catch (IOException e) {
            Log.e(TAG, "Emotion model not found. Using fallback detection based on facial expressions.", e);
            // Removed Toast to avoid annoying user, fallback is handled in FaceDetectorProcessor
        }

        faceDetectorProcessor = new FaceDetectorProcessor(emotionDetector, repository);
        faceDetectorProcessor.setListener((count, topEmotion) -> {
            if (isAdded() && binding != null) {
                binding.getRoot().post(() -> {
                    if (binding != null) {
                        binding.faceCountText.setText("Faces: " + count);
                        binding.emotionText.setText("Emotion: " + topEmotion);
                    }
                });
            }
        });

        cameraExecutor = Executors.newSingleThreadExecutor();

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUESTS);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(requireContext());

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Camera initialization failed", e);
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void bindCameraUseCases(@NonNull ProcessCameraProvider cameraProvider) {
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                .build();

        imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, image -> {
            FragmentCameraBinding b = binding;
            if (faceDetectorProcessor != null && b != null) {
                faceDetectorProcessor.processImageProxy(image, b.graphicOverlay);
            } else {
                image.close();
            }
        });

        try {
            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(getViewLifecycleOwner(), cameraSelector, preview, imageAnalysis);
        } catch (Exception e) {
            Log.e(TAG, "Use case binding failed", e);
        }
    }

    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUESTS && allPermissionsGranted()) {
            startCamera();
        }
    }

    @Override
    public void onDestroyView() {
        if (imageAnalysis != null) {
            imageAnalysis.clearAnalyzer();
        }
        if (faceDetectorProcessor != null) {
            faceDetectorProcessor.stop();
        }
        if (emotionDetector != null) {
            emotionDetector.close();
        }
        cameraExecutor.shutdown();
        super.onDestroyView();
        binding = null;
    }
}
