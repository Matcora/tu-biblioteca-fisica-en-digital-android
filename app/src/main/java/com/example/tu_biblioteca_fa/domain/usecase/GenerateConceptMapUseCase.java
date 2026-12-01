package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.ConceptMapData;
import com.example.tu_biblioteca_fa.domain.model.ConceptNode;
import com.example.tu_biblioteca_fa.domain.model.ConceptRelation;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;

import java.util.ArrayList;
import java.util.List;

/**
 * Caso de uso para sintetizar visualmente el contenido en un mapa conceptual interactivo (Estrategia 3 Kano).
 */
public class GenerateConceptMapUseCase {

    public ConceptMapData execute(ScannedPage page) {
        String title = page != null && page.getChapterTitle() != null ? page.getChapterTitle() : "Mapa Conceptual";
        String body = page != null && page.getEditedText() != null ? page.getEditedText().toLowerCase() : "";

        List<ConceptNode> nodes = new ArrayList<>();
        List<ConceptRelation> relations = new ArrayList<>();

        if (title.contains("Metodología") || body.contains("planteamiento")) {
            nodes.add(new ConceptNode("n1", "Planteamiento del Problema", "PRIMARY", 0.50f, 0.14f));
            nodes.add(new ConceptNode("n2", "Método Científico", "SECONDARY", 0.24f, 0.44f));
            nodes.add(new ConceptNode("n3", "Objetivos de Estudio", "SECONDARY", 0.76f, 0.44f));
            nodes.add(new ConceptNode("n4", "Preguntas Claras", "INSIGHT", 0.28f, 0.78f));
            nodes.add(new ConceptNode("n5", "Validación Empírica", "INSIGHT", 0.72f, 0.78f));

            relations.add(new ConceptRelation("n1", "n2", "núcleo de"));
            relations.add(new ConceptRelation("n1", "n3", "determina"));
            relations.add(new ConceptRelation("n2", "n4", "formaliza"));
            relations.add(new ConceptRelation("n3", "n5", "orienta"));
            relations.add(new ConceptRelation("n4", "n5", "conduce a"));
        } else if (title.contains("Sociología") || body.contains("acción social") || body.contains("sociología")) {
            nodes.add(new ConceptNode("n1", "Acción Social", "PRIMARY", 0.50f, 0.14f));
            nodes.add(new ConceptNode("n2", "Sentido Subjetivo", "SECONDARY", 0.25f, 0.45f));
            nodes.add(new ConceptNode("n3", "Explicación Causal", "SECONDARY", 0.75f, 0.45f));
            nodes.add(new ConceptNode("n4", "Conducta Humana", "INSIGHT", 0.50f, 0.78f));

            relations.add(new ConceptRelation("n1", "n2", "orientada por"));
            relations.add(new ConceptRelation("n1", "n3", "permite"));
            relations.add(new ConceptRelation("n2", "n4", "da sentido a"));
            relations.add(new ConceptRelation("n3", "n4", "interpreta"));
        } else if (title.contains("Algoritmos") || body.contains("algoritmo") || body.contains("big-o")) {
            nodes.add(new ConceptNode("n1", "Análisis de Algoritmos", "PRIMARY", 0.50f, 0.14f));
            nodes.add(new ConceptNode("n2", "Notación Big-O", "SECONDARY", 0.25f, 0.45f));
            nodes.add(new ConceptNode("n3", "O(n log n) vs O(n²)", "SECONDARY", 0.75f, 0.45f));
            nodes.add(new ConceptNode("n4", "Escalabilidad", "INSIGHT", 0.50f, 0.78f));

            relations.add(new ConceptRelation("n1", "n2", "se mide con"));
            relations.add(new ConceptRelation("n1", "n3", "compara"));
            relations.add(new ConceptRelation("n2", "n4", "optimiza"));
            relations.add(new ConceptRelation("n3", "n4", "garantiza"));
        } else {
            nodes.add(new ConceptNode("n1", "Concepto Central", "PRIMARY", 0.50f, 0.15f));
            nodes.add(new ConceptNode("n2", "Fundamento Teórico", "SECONDARY", 0.25f, 0.46f));
            nodes.add(new ConceptNode("n3", "Aplicación Práctica", "SECONDARY", 0.75f, 0.46f));
            nodes.add(new ConceptNode("n4", "Conclusión / Respaldo", "INSIGHT", 0.50f, 0.78f));

            relations.add(new ConceptRelation("n1", "n2", "se basa en"));
            relations.add(new ConceptRelation("n1", "n3", "se proyecta a"));
            relations.add(new ConceptRelation("n2", "n4", "valida"));
            relations.add(new ConceptRelation("n3", "n4", "confirma"));
        }

        return new ConceptMapData(title, nodes, relations);
    }
}
