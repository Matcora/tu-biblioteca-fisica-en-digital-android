package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;

/**
 * Representa una palabra con bajo umbral de confianza identificada por el motor OCR,
 * con una o más sugerencias de corrección en un toque (Estrategia 2 Kano).
 */
public class DoubtfulWord implements Serializable {
    private final String detectedWord;
    private final String suggestion;
    private final int startIndex;
    private final int endIndex;
    private final float confidence;

    public DoubtfulWord(String detectedWord, String suggestion, int startIndex, int endIndex, float confidence) {
        this.detectedWord = detectedWord;
        this.suggestion = suggestion;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.confidence = confidence;
    }

    public String getDetectedWord() {
        return detectedWord;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public float getConfidence() {
        return confidence;
    }
}
