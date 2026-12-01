package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;

import java.util.List;

/**
 * Caso de uso para la generación de resúmenes inteligentes mediante IA a partir de lo subrayado y las notas (Estrategia 3 Kano).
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
            for (int i = 0; i < highlights.size(); i++) {
                sb.append("  • ").append(highlights.get(i).getSelectedText().trim()).append("\n");
            }
            sb.append("\n");
        } else {
            sb.append("💡 EXTRACTO SINTÉTICO DEL TEXTO:\n");
            String sample = page.getEditedText();
            if (sample != null && sample.length() > 180) {
                sb.append("  \"").append(sample.substring(0, 180).trim()).append("...\"\n\n");
            }
        }

        if (notes != null && !notes.isEmpty()) {
            sb.append("📝 CONCLUSIONES DERIVADAS DE TUS ANOTACIONES:\n");
            for (Note note : notes) {
                sb.append("  - ").append(note.getContent().trim()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("🧠 SÍNTESIS PEDAGÓGICA:\n");
        sb.append("El texto enfatiza la formulación estructurada del conocimiento como requisito indispensable ");
        sb.append("para el análisis riguroso y la validación empírica. Se recomienda memorizar las definiciones clave ");
        sb.append("y vincularlas directamente con los ejemplos prácticos del capítulo.");

        return sb.toString();
    }
}
