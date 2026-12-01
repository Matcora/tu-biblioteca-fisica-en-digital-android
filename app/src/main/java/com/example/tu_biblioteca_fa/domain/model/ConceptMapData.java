package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Contenedor del grafo de mapa conceptual.
 */
public class ConceptMapData implements Serializable {
    private final String title;
    private final List<ConceptNode> nodes;
    private final List<ConceptRelation> relations;

    public ConceptMapData(String title, List<ConceptNode> nodes, List<ConceptRelation> relations) {
        this.title = title;
        this.nodes = nodes != null ? nodes : new ArrayList<>();
        this.relations = relations != null ? relations : new ArrayList<>();
    }

    public String getTitle() {
        return title;
    }

    public List<ConceptNode> getNodes() {
        return nodes;
    }

    public List<ConceptRelation> getRelations() {
        return relations;
    }

    public ConceptNode findNodeById(String id) {
        if (id == null) return null;
        for (ConceptNode node : nodes) {
            if (id.equals(node.getId())) {
                return node;
            }
        }
        return null;
    }
}
