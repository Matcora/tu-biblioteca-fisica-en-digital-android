package com.example.tu_biblioteca_fa.presentation.ui.scan;

import android.content.res.ColorStateList;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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

import java.util.UUID;

/**
 * Pantalla 1: Escanear (Foto a Texto - Función principal Kano).
 * Permite encuadrar la página del libro, alternar auto-recorte, flash, modo lote y procesar OCR.
 */
public class ScanFragment extends Fragment {

    private ViewfinderView viewfinder;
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
    private int batchCounter = 1;

    private PerformOcrUseCase performOcrUseCase;
    private SavePageUseCase savePageUseCase;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingCaptureRunnable;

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

        setupSamplesSpinner();
        updateToggleStyles();
        setupListeners();
    }

    private void setupSamplesSpinner() {
        String[] samples = new String[]{
                "Sampieri - Metodología (Pág. 45)",
                "Weber - Acción Social (Pág. 12)",
                "Weiss - Algoritmos (Pág. 78)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), R.layout.spinner_scan_item, samples);
        adapter.setDropDownViewResource(R.layout.spinner_scan_dropdown_item);
        spinnerSamples.setAdapter(adapter);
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
            Toast.makeText(getContext(), isFlashOn ? "Flash encendido para captura clara" : "Flash apagado", Toast.LENGTH_SHORT).show();
        });

        btnBatchToggle.setOnClickListener(v -> {
            isBatchMode = !isBatchMode;
            if (isBatchMode) {
                batchCounter = 1;
            }
            updateToggleStyles();
            Toast.makeText(getContext(), isBatchMode ? "Modo lote activado: captura varias páginas seguidas" : "Modo normal", Toast.LENGTH_SHORT).show();
        });

        btnGallery.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Cargando página seleccionada desde galería...", Toast.LENGTH_SHORT).show();
            triggerCapture();
        });

        btnCapture.setOnClickListener(v -> triggerCapture());
    }

    private void triggerCapture() {
        if (pendingCaptureRunnable != null) {
            return;
        }
        layoutProcessing.setVisibility(View.VISIBLE);
        btnCapture.setEnabled(false);

        int sampleIndex = Math.max(0, spinnerSamples.getSelectedItemPosition());

        pendingCaptureRunnable = () -> {
            pendingCaptureRunnable = null;
            if (!isAdded() || getView() == null) return;

            OcrResult result = performOcrUseCase.executeSample(sampleIndex, isAutoCropActive);
            layoutProcessing.setVisibility(View.GONE);
            btnCapture.setEnabled(true);

            String pageId = UUID.randomUUID().toString();
            String bookId;
            if (sampleIndex == 0) {
                bookId = "book_sampieri";
            } else if (sampleIndex == 1) {
                bookId = "book_weber";
            } else {
                bookId = "book_weiss";
            }

            long now = System.currentTimeMillis();
            ScannedPage page = new ScannedPage(
                    pageId,
                    bookId,
                    result.getDetectedChapter(),
                    result.getDetectedPageNumber(),
                    result.getText(),
                    result.getText(),
                    null,
                    now,
                    now
            );

            savePageUseCase.execute(page);

            Toast.makeText(
                    getContext(),
                    "OCR completado (" + Math.round(result.getAverageConfidence() * 100) + "% confianza en " + result.getProcessingTimeMs() + "ms)",
                    Toast.LENGTH_SHORT
            ).show();

            if (isBatchMode) {
                batchCounter++;
                tvBatchIndicator.setText(getString(R.string.scan_batch_indicator_format, batchCounter));
                Toast.makeText(getContext(), "Página " + (batchCounter - 1) + " guardada. Toma la siguiente foto.", Toast.LENGTH_SHORT).show();
            } else if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToEditor(pageId);
            }
        };

        mainHandler.postDelayed(pendingCaptureRunnable, 600);
    }

    @Override
    public void onDestroyView() {
        if (pendingCaptureRunnable != null) {
            mainHandler.removeCallbacks(pendingCaptureRunnable);
            pendingCaptureRunnable = null;
        }
        super.onDestroyView();
    }
}
