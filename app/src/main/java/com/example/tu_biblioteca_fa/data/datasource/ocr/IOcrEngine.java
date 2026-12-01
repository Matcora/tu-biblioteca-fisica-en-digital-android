package com.example.tu_biblioteca_fa.data.datasource.ocr;

import android.graphics.Bitmap;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;

/**
 * Contrato interno para motores de OCR (permite intercambiar entre Tesseract, ML Kit o Simulado).
 */
public interface IOcrEngine {
    OcrResult recognizeText(Bitmap bitmap, boolean autoCrop);
    OcrResult getPreloadedSample(int index, boolean autoCrop);
}
