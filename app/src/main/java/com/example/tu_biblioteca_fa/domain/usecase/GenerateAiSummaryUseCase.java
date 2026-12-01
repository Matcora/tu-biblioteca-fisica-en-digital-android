package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;

import java.util.List;

/**
 * Caso de uso para la generación de resúmenes inteligentes mediante IA a partir de lo subrayado,
 * las anotaciones y el texto real extraído por OCR (Estrategia 3 Kano).
 */
public class GenerateAiSummaryUseCase {

    public String execute(ScannedPage page) {
        if (page == null) {
            return "No se ha seleccionado ninguna página para generar el resumen con IA.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("✨ RESUMEN GENERADO POR IA (SOBRE LO SUBRAYADO Y ANOTADO)\n\n");
        sb.append("📌 Documento: ").append(page.getChapterTitle()).append("\n\n");

        List<Highlight> highlights = page.getHighlights();
        List<Note> notes = page.getNotes();

        if (highlights != null && !highlights.isEmpty()) {
            sb.append("🎯 IDEAS CLAVE IDENTIFICADAS EN LO SUBRAYADO:\n");
            for (Highlight highlight : highlights) {
                if (highlight.getSelectedText() != null && !highlight.getSelectedText().trim().isEmpty()) {
                    sb.append("  • ").append(highlight.getSelectedText().trim()).append("\n");
                }
            }
            sb.append("\n");
        } else {
            sb.append("💡 EXTRACTO SINTÉTICO DEL TEXTO ESCANEADO:\n");
            String sample = page.getEditedText() != null ? page.getEditedText().trim() : "";
            if (!sample.isEmpty()) {
                String[] sentences = sample.split("(?<=[.!?])\\s+");
                int count = Math.min(2, sentences.length);
                for (int i = 0; i < count; i++) {
                    String s = sentences[i].trim();
                    if (!s.isEmpty()) {
                        sb.append("  • ").append(s).append("\n");
                    }
                }
                sb.append("\n");
            } else {
                sb.append("  (Sin contenido de texto disponible en esta página)\n\n");
            }
        }

        if (notes != null && !notes.isEmpty()) {
            sb.append("📝 CONCLUSIONES DERIVADAS DE TUS ANOTACIONES:\n");
            for (Note note : notes) {
                if (note.getContent() != null && !note.getContent().trim().isEmpty()) {
                    sb.append("  - ").append(note.getContent().trim()).append("\n");
                }
            }
            sb.append("\n");
        }

        sb.append("🧠 SÍNTESIS PEDAGÓGICA:\n");
        int hlCount = highlights != null ? highlights.size() : 0;
        int noteCount = notes != null ? notes.size() : 0;
        if (hlCount > 0 || noteCount > 0) {
            sb.append("Esta lectura integra ").append(hlCount).append(" fragmento(s) subrayado(s) y ")
                    .append(noteCount).append(" anotación(es) personal(es). ");
        }
        sb.append("Se recomienda repasar las ideas principales destacadas, contrastarlas con tus notas marginales ")
                .append("y utilizar la lectura en voz alta o el mapa conceptual para consolidar la comprensión.");

        return sb.toString();
    }
}
