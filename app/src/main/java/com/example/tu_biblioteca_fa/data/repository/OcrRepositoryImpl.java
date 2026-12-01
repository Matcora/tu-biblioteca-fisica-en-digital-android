package com.example.tu_biblioteca_fa.data.repository;

import android.graphics.Bitmap;
import com.example.tu_biblioteca_fa.data.datasource.ocr.IOcrEngine;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;
import com.example.tu_biblioteca_fa.domain.repository.IOcrRepository;

/**
 * Implementación del repositorio OCR comunicándose con el motor OCR desacoplado.
 */
public class OcrRepositoryImpl implements IOcrRepository {

    private final IOcrEngine ocrEngine;

    public OcrRepositoryImpl(IOcrEngine ocrEngine) {
        this.ocrEngine = ocrEngine;
    }

    @Override
    public OcrResult processImage(Bitmap bitmap, boolean autoCropEnabled) {
        return ocrEngine.recognizeText(bitmap, autoCropEnabled);
    }

    @Override
    public OcrResult processSamplePage(int sampleIndex, boolean autoCropEnabled) {
        return ocrEngine.getPreloadedSample(sampleIndex, autoCropEnabled);
    }
}
