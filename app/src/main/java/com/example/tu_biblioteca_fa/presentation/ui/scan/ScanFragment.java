package com.example.tu_biblioteca_fa.presentation.ui.scan;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.tu_biblioteca_fa.MainActivity;
import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.di.ServiceLocator;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.usecase.PerformOcrUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.SavePageUseCase;
import com.google.android.material.button.MaterialButton;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pantalla 1: Escanear (Foto a Texto - Función principal Kano).
 * Implementa cámara real con CameraX, control de flash/linterna, auto-recorte real,
 * selector de imágenes de galería y reconocimiento OCR offline con Google ML Kit.
 */
public class ScanFragment extends Fragment {

    private ViewfinderView viewfinder;
    private PreviewView previewView;
    private MaterialButton btnAutoCrop;
    private MaterialButton btnFlash;
    private MaterialButton btnGallery;
    private MaterialButton btnBatchToggle;
    private ImageButton btnCapture;
    private Spinner spinnerSamples;
    private LinearLayout layoutProcessing;
    private TextView tvBatchIndicator;

    private boolean isAutoCropActive = true;
    private boolean isFlashOn = false;
    private boolean isBatchMode = false;
    private boolean isProcessing = false;
    private int batchCounter = 1;

    private PerformOcrUseCase performOcrUseCase;
    private SavePageUseCase savePageUseCase;

    private ProcessCameraProvider cameraProvider;
    private Camera boundCamera;
    private ImageCapture imageCapture;
    private ExecutorService workerExecutor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<String> galleryPermissionLauncher;
    private ActivityResultLauncher<PickVisualMediaRequest> photoPickerLauncher;
    private ActivityResultLauncher<String> legacyGalleryLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        workerExecutor = Executors.newSingleThreadExecutor();
        registerActivityResultLaunchers();
    }

    private void registerActivityResultLaunchers() {
        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (!isAdded()) return;
                    if (granted) {
                        startCamera();
                    } else {
                        Toast.makeText(
                                getContext(),
                                "Permiso de cámara denegado. Puedes otorgarlo en Ajustes o usar la Galería.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        galleryPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (!isAdded()) return;
                    if (granted) {
                        launchImagePicker();
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        // El Photo Picker del sistema funciona sin acceso completo a la galería
                        launchImagePicker();
                    } else {
                        Toast.makeText(
                                getContext(),
                                "Se requiere permiso de acceso a imágenes para abrir la galería.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        photoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null && isAdded()) {
                        processGalleryImageUri(uri);
                    }
                }
        );

        legacyGalleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && isAdded()) {
                        processGalleryImageUri(uri);
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_scan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ServiceLocator sl = ServiceLocator.getInstance();
        performOcrUseCase = sl.getPerformOcrUseCase();
        savePageUseCase = sl.getSavePageUseCase();

        viewfinder = view.findViewById(R.id.viewfinder);
        btnAutoCrop = view.findViewById(R.id.btnAutoCrop);
        btnFlash = view.findViewById(R.id.btnFlash);
        btnGallery = view.findViewById(R.id.btnGallery);
        btnBatchToggle = view.findViewById(R.id.btnBatchToggle);
        btnCapture = view.findViewById(R.id.btnCapture);
        spinnerSamples = view.findViewById(R.id.spinnerSamples);
        layoutProcessing = view.findViewById(R.id.layoutProcessing);
        tvBatchIndicator = view.findViewById(R.id.tvBatchIndicator);

        attachCameraPreviewBehindViewfinder(view);
        setupBookDestinationSpinner();
        updateToggleStyles();
        setupListeners();

        ensureCameraPermissionAndStart();
    }

    /**
     * Inserta el CameraX PreviewView detrás del ViewfinderView manteniendo
     * exactamente intacto el layout, estilos, posiciones y paleta del diseño.
     */
    private void attachCameraPreviewBehindViewfinder(View rootView) {
        if (!(rootView instanceof ConstraintLayout)) return;
        ConstraintLayout parent = (ConstraintLayout) rootView;

        previewView = new PreviewView(requireContext());
        previewView.setId(View.generateViewId());
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);

        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_CONSTRAINT,
                ConstraintLayout.LayoutParams.MATCH_CONSTRAINT
        );
        params.topToTop = R.id.viewfinder;
        params.bottomToBottom = R.id.viewfinder;
        params.startToStart = R.id.viewfinder;
        params.endToEnd = R.id.viewfinder;

        parent.addView(previewView, 0, params);
    }

    private void setupBookDestinationSpinner() {
        String[] books = new String[]{
                "Sampieri - Metodología (Pág. 45)",
                "Weber - Acción Social (Pág. 12)",
                "Weiss - Algoritmos (Pág. 78)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), R.layout.spinner_scan_item, books);
        adapter.setDropDownViewResource(R.layout.spinner_scan_dropdown_item);
        spinnerSamples.setAdapter(adapter);
    }

    private void ensureCameraPermissionAndStart() {
        if (hasCameraPermission()) {
            startCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private String getRequiredGalleryPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_IMAGES;
        }
        return Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private void startCamera() {
        if (!isAdded() || previewView == null) return;

        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(requireContext());
        future.addListener(() -> {
            if (!isAdded() || getView() == null) return;
            try {
                cameraProvider = future.get();
                bindCameraUseCases();
            } catch (Exception e) {
                Toast.makeText(getContext(), "No se pudo inicializar la cámara del dispositivo", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void bindCameraUseCases() {
        if (cameraProvider == null || previewView == null || !isAdded()) return;

        try {
            CameraSelector cameraSelector = cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                    ? CameraSelector.DEFAULT_BACK_CAMERA
                    : CameraSelector.DEFAULT_FRONT_CAMERA;

            Preview preview = new Preview.Builder().build();
            preview.setSurfaceProvider(previewView.getSurfaceProvider());

            imageCapture = new ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setFlashMode(isFlashOn ? ImageCapture.FLASH_MODE_ON : ImageCapture.FLASH_MODE_OFF)
                    .build();

            cameraProvider.unbindAll();
            boundCamera = cameraProvider.bindToLifecycle(
                    getViewLifecycleOwner(),
                    cameraSelector,
                    preview,
                    imageCapture
            );
            applyTorchState();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Cámara no disponible en este dispositivo", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyTorchState() {
        if (boundCamera != null && boundCamera.getCameraInfo().hasFlashUnit()) {
            boundCamera.getCameraControl().enableTorch(isFlashOn);
        }
        if (imageCapture != null) {
            imageCapture.setFlashMode(isFlashOn ? ImageCapture.FLASH_MODE_ON : ImageCapture.FLASH_MODE_OFF);
        }
    }

    private void updateToggleStyles() {
        if (!isAdded()) return;
        int amber = ContextCompat.getColor(requireContext(), R.color.brand_amber);
        int amberSoft = ContextCompat.getColor(requireContext(), R.color.brand_amber_soft);

        btnAutoCrop.setBackgroundTintList(ColorStateList.valueOf(isAutoCropActive ? amber : amberSoft));
        btnAutoCrop.setIconResource(isAutoCropActive ? R.drawable.ic_check : R.drawable.ic_crop);

        btnFlash.setBackgroundTintList(ColorStateList.valueOf(isFlashOn ? amber : amberSoft));
        btnFlash.setText(isFlashOn ? R.string.scan_btn_flash_on : R.string.scan_btn_flash);

        btnBatchToggle.setText(isBatchMode ? R.string.scan_btn_batch_on : R.string.scan_btn_batch);
        tvBatchIndicator.setVisibility(isBatchMode ? View.VISIBLE : View.GONE);
        if (isBatchMode) {
            tvBatchIndicator.setText(getString(R.string.scan_batch_indicator_format, batchCounter));
        }
    }

    private void setupListeners() {
        btnAutoCrop.setOnClickListener(v -> {
            isAutoCropActive = !isAutoCropActive;
            viewfinder.setAutoCropActive(isAutoCropActive);
            updateToggleStyles();
            Toast.makeText(getContext(), isAutoCropActive ? "Auto-recorte activado" : "Auto-recorte desactivado", Toast.LENGTH_SHORT).show();
        });

        btnFlash.setOnClickListener(v -> {
            isFlashOn = !isFlashOn;
            updateToggleStyles();

            if (boundCamera != null && boundCamera.getCameraInfo().hasFlashUnit()) {
                applyTorchState();
                Toast.makeText(getContext(), isFlashOn ? "Flash/linterna encendido" : "Flash/linterna apagado", Toast.LENGTH_SHORT).show();
            } else {
                if (imageCapture != null) {
                    imageCapture.setFlashMode(isFlashOn ? ImageCapture.FLASH_MODE_ON : ImageCapture.FLASH_MODE_OFF);
                }
                Toast.makeText(
                        getContext(),
                        isFlashOn ? "Flash activado (sin linterna física disponible)" : "Flash apagado",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnBatchToggle.setOnClickListener(v -> {
            isBatchMode = !isBatchMode;
            if (isBatchMode) {
                batchCounter = 1;
            }
            updateToggleStyles();
            Toast.makeText(getContext(), isBatchMode ? "Modo lote activado: captura varias páginas seguidas" : "Modo normal", Toast.LENGTH_SHORT).show();
        });

        btnGallery.setOnClickListener(v -> openGalleryWithPermission());
        btnCapture.setOnClickListener(v -> captureFromCamera());
    }

    private void openGalleryWithPermission() {
        if (isProcessing || !isAdded()) return;
        String permission = getRequiredGalleryPermission();
        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            launchImagePicker();
        } else {
            galleryPermissionLauncher.launch(permission);
        }
    }

    private void launchImagePicker() {
        try {
            if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(requireContext())) {
                photoPickerLauncher.launch(
                        new PickVisualMediaRequest.Builder()
                                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                .build()
                );
            } else {
                legacyGalleryLauncher.launch("image/*");
            }
        } catch (Exception e) {
            legacyGalleryLauncher.launch("image/*");
        }
    }

    private void captureFromCamera() {
        if (isProcessing || !isAdded()) return;

        if (!hasCameraPermission()) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }

        if (imageCapture == null) {
            Toast.makeText(getContext(), "Inicializando cámara, intenta de nuevo en un momento…", Toast.LENGTH_SHORT).show();
            startCamera();
            return;
        }

        setProcessingState(true);
        Context appContext = requireContext().getApplicationContext();
        File scansDir = new File(appContext.getFilesDir(), "scans");
        if (!scansDir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            scansDir.mkdirs();
        }
        File photoFile = new File(scansDir, "scan_" + System.currentTimeMillis() + ".jpg");

        final RectF frameRectCopy = new RectF(viewfinder.getFrameRect());
        final int vfWidth = viewfinder.getWidth();
        final int vfHeight = viewfinder.getHeight();
        final boolean applyCrop = isAutoCropActive;
        final int selectedBookIndex = Math.max(0, spinnerSamples.getSelectedItemPosition());

        ImageCapture.OutputFileOptions outputOptions =
                new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(outputOptions, workerExecutor, new ImageCapture.OnImageSavedCallback() {
            @Override
            public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                try {
                    Bitmap bitmap = BitmapImageUtils.decodeFileWithExif(photoFile);
                    if (bitmap == null) {
                        postProcessingError("No se pudo leer la fotografía capturada.");
                        return;
                    }
                    if (applyCrop && vfWidth > 0 && vfHeight > 0) {
                        bitmap = BitmapImageUtils.cropToViewfinderRatio(bitmap, frameRectCopy, vfWidth, vfHeight);
                    }
                    runOcrAndPersist(bitmap, Uri.fromFile(photoFile).toString(), applyCrop, selectedBookIndex);
                } catch (Exception e) {
                    postProcessingError("Error al procesar la imagen capturada.");
                }
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                postProcessingError("No se pudo capturar la foto: " + exception.getMessage());
            }
        });
    }

    private void processGalleryImageUri(@NonNull Uri uri) {
        if (isProcessing || !isAdded()) return;

        setProcessingState(true);
        Context appContext = requireContext().getApplicationContext();
        final int selectedBookIndex = Math.max(0, spinnerSamples.getSelectedItemPosition());

        workerExecutor.execute(() -> {
            try {
                Bitmap bitmap = BitmapImageUtils.decodeUriWithExif(appContext.getContentResolver(), uri);
                if (bitmap == null) {
                    postProcessingError("No se pudo cargar la imagen seleccionada de la galería.");
                    return;
                }
                runOcrAndPersist(bitmap, uri.toString(), false, selectedBookIndex);
            } catch (Exception e) {
                postProcessingError("Error al leer la imagen seleccionada.");
            }
        });
    }

    /**
     * Ejecuta ML Kit OCR en hilo de fondo, guarda la página en SQLite con respaldo automático
     * y navega al Editor (o continúa capturando si Modo Lote está activo).
     */
    private void runOcrAndPersist(Bitmap bitmap, String imageUri, boolean autoCropApplied, int selectedBookIndex) {
        OcrResult result;
        try {
            result = performOcrUseCase.execute(bitmap, autoCropApplied);
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }

        if (result == null || result.getText() == null || result.getText().trim().isEmpty()) {
            postProcessingError("No se detectó texto legible. Enfoca mejor la página o elige otra imagen.");
            return;
        }

        String pageId = UUID.randomUUID().toString();
        String bookId = resolveBookId(selectedBookIndex);
        long now = System.currentTimeMillis();

        ScannedPage page = new ScannedPage(
                pageId,
                bookId,
                result.getDetectedChapter(),
                result.getDetectedPageNumber(),
                result.getText(),
                result.getText(),
                imageUri,
                now,
                now
        );

        savePageUseCase.execute(page);

        mainHandler.post(() -> {
            if (!isAdded() || getView() == null) return;
            setProcessingState(false);

            Toast.makeText(
                    getContext(),
                    "OCR completado (" + Math.round(result.getAverageConfidence() * 100) + "% confianza en " + result.getProcessingTimeMs() + "ms)",
                    Toast.LENGTH_SHORT
            ).show();

            if (isBatchMode) {
                batchCounter++;
                tvBatchIndicator.setText(getString(R.string.scan_batch_indicator_format, batchCounter));
                Toast.makeText(getContext(), "Página " + (batchCounter - 1) + " guardada y respaldada. Toma la siguiente foto.", Toast.LENGTH_SHORT).show();
            } else if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToEditor(pageId);
            }
        });
    }

    private String resolveBookId(int index) {
        if (index == 0) return "book_sampieri";
        if (index == 1) return "book_weber";
        return "book_weiss";
    }

    private void postProcessingError(String message) {
        mainHandler.post(() -> {
            if (!isAdded() || getView() == null) return;
            setProcessingState(false);
            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        });
    }

    private void setProcessingState(boolean processing) {
        this.isProcessing = processing;
        if (layoutProcessing != null) {
            layoutProcessing.setVisibility(processing ? View.VISIBLE : View.GONE);
        }
        if (btnCapture != null) {
            btnCapture.setEnabled(!processing);
        }
        if (btnGallery != null) {
            btnGallery.setEnabled(!processing);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (boundCamera != null && boundCamera.getCameraInfo().hasFlashUnit() && isFlashOn) {
            boundCamera.getCameraControl().enableTorch(false);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (boundCamera != null && isFlashOn) {
            applyTorchState();
        }
    }

    @Override
    public void onDestroyView() {
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
        boundCamera = null;
        imageCapture = null;
        previewView = null;
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        if (workerExecutor != null && !workerExecutor.isShutdown()) {
            workerExecutor.shutdown();
        }
        super.onDestroy();
    }
}
