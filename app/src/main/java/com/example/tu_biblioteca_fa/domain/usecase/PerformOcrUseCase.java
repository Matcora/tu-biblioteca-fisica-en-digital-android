package com.example.tu_biblioteca_fa.domain.usecase;

import android.graphics.Bitmap;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;
import com.example.tu_biblioteca_fa.domain.repository.IOcrRepository;

/**
 * Caso de uso para ejecutar el procesamiento OCR sobre una imagen capturada o seleccionada.
 */
public class PerformOcrUseCase {
    private final IOcrRepository ocrRepository;

    public PerformOcrUseCase(IOcrRepository ocrRepository) {
        this.ocrRepository = ocrRepository;
    }

    public OcrResult execute(Bitmap bitmap, boolean autoCropEnabled) {
        return ocrRepository.processImage(bitmap, autoCropEnabled);
    }

    public OcrResult executeSample(int sampleIndex, boolean autoCropEnabled) {
        return ocrRepository.processSamplePage(sampleIndex, autoCropEnabled);
    }
}
