package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Resultado estructurado del procesamiento OCR y auto-recorte.
 */
public class OcrResult implements Serializable {
    private final String text;
    private final float averageConfidence;
    private final long processingTimeMs;
    private final boolean autoCropApplied;
    private final List<DoubtfulWord> doubtfulWords;
    private final String detectedChapter;
    private final int detectedPageNumber;

    public OcrResult(String text, float averageConfidence, long processingTimeMs,
                     boolean autoCropApplied, List<DoubtfulWord> doubtfulWords,
                     String detectedChapter, int detectedPageNumber) {
        this.text = text;
        this.averageConfidence = averageConfidence;
        this.processingTimeMs = processingTimeMs;
        this.autoCropApplied = autoCropApplied;
        this.doubtfulWords = doubtfulWords != null ? doubtfulWords : new ArrayList<>();
        this.detectedChapter = detectedChapter;
        this.detectedPageNumber = detectedPageNumber;
    }

    public String getText() {
        return text;
    }

    public float getAverageConfidence() {
        return averageConfidence;
    }

    public long getProcessingTimeMs() {
        return processingTimeMs;
    }

    public boolean isAutoCropApplied() {
        return autoCropApplied;
    }

    public List<DoubtfulWord> getDoubtfulWords() {
        return doubtfulWords;
    }

    public String getDetectedChapter() {
        return detectedChapter;
    }

    public int getDetectedPageNumber() {
        return detectedPageNumber;
    }
}
