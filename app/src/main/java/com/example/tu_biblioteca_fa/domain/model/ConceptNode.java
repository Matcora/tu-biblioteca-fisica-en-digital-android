package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;

/**
 * Nodo en el mapa conceptual generado por IA a partir de las notas y texto subrayado.
 */
public class ConceptNode implements Serializable {
    private final String id;
    private final String label;
    private final String category; // e.g. "PRIMARY", "SECONDARY", "INSIGHT"
    private float normalizedX; // Coordenada relativa 0.0 - 1.0 para renderizado flexible
    private float normalizedY;

    public ConceptNode(String id, String label, String category, float normalizedX, float normalizedY) {
        this.id = id;
        this.label = label;
        this.category = category;
        this.normalizedX = normalizedX;
        this.normalizedY = normalizedY;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getCategory() {
        return category;
    }

    public float getNormalizedX() {
        return normalizedX;
    }

    public void setNormalizedX(float normalizedX) {
        this.normalizedX = normalizedX;
    }

    public float getNormalizedY() {
        return normalizedY;
    }

    public void setNormalizedY(float normalizedY) {
        this.normalizedY = normalizedY;
    }
}
