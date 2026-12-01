package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;

/**
 * Conexión dirigida entre dos nodos del mapa conceptual con un verbo o etiqueta de relación.
 */
public class ConceptRelation implements Serializable {
    private final String sourceNodeId;
    private final String targetNodeId;
    private final String relationLabel;

    public ConceptRelation(String sourceNodeId, String targetNodeId, String relationLabel) {
        this.sourceNodeId = sourceNodeId;
        this.targetNodeId = targetNodeId;
        this.relationLabel = relationLabel;
    }

    public String getSourceNodeId() {
        return sourceNodeId;
    }

    public String getTargetNodeId() {
        return targetNodeId;
    }

    public String getRelationLabel() {
        return relationLabel;
    }
}
