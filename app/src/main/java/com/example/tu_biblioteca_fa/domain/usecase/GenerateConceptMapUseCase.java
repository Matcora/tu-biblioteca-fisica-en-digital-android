package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.ConceptMapData;
import com.example.tu_biblioteca_fa.domain.model.ConceptNode;
import com.example.tu_biblioteca_fa.domain.model.ConceptRelation;
import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Caso de uso para sintetizar visualmente el contenido en un mapa conceptual interactivo (Estrategia 3 Kano).
 * Genera nodos temáticos para lecturas académicas y extrae conceptos clave dinámicamente
 * de cualquier texto real escaneado mediante ML Kit OCR.
 */
public class GenerateConceptMapUseCase {

    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
            "para", "como", "esta", "este", "estos", "estas", "pero", "porque", "sobre",
            "entre", "desde", "hasta", "donde", "cuando", "quien", "cual", "todo", "toda",
            "todos", "todas", "tambien", "también", "solo", "sólo", "tiene", "tienen",
            "puede", "pueden", "debe", "deben", "forma", "manera", "cada", "mas", "más",
            "menos", "muy", "uno", "una", "unos", "unas", "del", "las", "los", "con", "sin",
            "por", "que", "son", "ser", "fue", "han", "hay", "sus", "ese", "esa", "eso",
            "the", "and", "for", "with", "that", "this", "from", "are", "was", "were"
    ));

    public ConceptMapData execute(ScannedPage page) {
        String title = page != null && page.getChapterTitle() != null ? page.getChapterTitle() : "Mapa Conceptual";
        String body = page != null && page.getEditedText() != null ? page.getEditedText().toLowerCase(Locale.ROOT) : "";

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
            List<String> extracted = extractTopKeywords(page);
            String c1 = extracted.size() > 0 ? extracted.get(0) : "Concepto Central";
            String c2 = extracted.size() > 1 ? extracted.get(1) : "Idea Principal";
            String c3 = extracted.size() > 2 ? extracted.get(2) : "Aplicación Clave";
            String c4 = extracted.size() > 3 ? extracted.get(3) : "Síntesis";

            nodes.add(new ConceptNode("n1", c1, "PRIMARY", 0.50f, 0.15f));
            nodes.add(new ConceptNode("n2", c2, "SECONDARY", 0.25f, 0.46f));
            nodes.add(new ConceptNode("n3", c3, "SECONDARY", 0.75f, 0.46f));
            nodes.add(new ConceptNode("n4", c4, "INSIGHT", 0.50f, 0.78f));

            relations.add(new ConceptRelation("n1", "n2", "se relaciona con"));
            relations.add(new ConceptRelation("n1", "n3", "se apoya en"));
            relations.add(new ConceptRelation("n2", "n4", "conduce a"));
            relations.add(new ConceptRelation("n3", "n4", "refuerza"));
        }

        return new ConceptMapData(title, nodes, relations);
    }

    private List<String> extractTopKeywords(ScannedPage page) {
        List<String> result = new ArrayList<>();
        if (page == null) return result;

        StringBuilder source = new StringBuilder();
        if (page.getHighlights() != null) {
            for (Highlight h : page.getHighlights()) {
                if (h.getSelectedText() != null) {
                    // Priorizar palabras presentes en subrayados
                    source.append(' ').append(h.getSelectedText()).append(' ').append(h.getSelectedText());
                }
            }
        }
        if (page.getEditedText() != null) {
            source.append(' ').append(page.getEditedText());
        }

        Map<String, Integer> freq = new HashMap<>();
        String[] tokens = source.toString().split("[^\\p{L}]+");
        for (String raw : tokens) {
            String w = raw.toLowerCase(Locale.ROOT).trim();
            if (w.length() < 5 || STOPWORDS.contains(w)) continue;
            Integer prev = freq.get(w);
            freq.put(w, prev == null ? 1 : prev + 1);
        }

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(freq.entrySet());
        sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        for (int i = 0; i < Math.min(4, sorted.size()); i++) {
            String w = sorted.get(i).getKey();
            result.add(Character.toUpperCase(w.charAt(0)) + w.substring(1));
        }
        return result;
    }
}
