package com.example.tu_biblioteca_fa.domain.repository;

import android.graphics.Bitmap;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;

/**
 * Contrato para el motor de escaneo y reconocimiento óptico de caracteres (OCR).
 */
public interface IOcrRepository {
    OcrResult processImage(Bitmap bitmap, boolean autoCropEnabled);
    OcrResult processSamplePage(int sampleIndex, boolean autoCropEnabled);
}
