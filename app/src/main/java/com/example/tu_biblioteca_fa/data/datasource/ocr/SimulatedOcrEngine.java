package com.example.tu_biblioteca_fa.data.datasource.ocr;

import android.graphics.Bitmap;
import com.example.tu_biblioteca_fa.domain.model.DoubtfulWord;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor OCR local e inteligente que procesa imágenes y páginas de muestra sin requerir internet (Estrategia 2).
 * Incluye detección de palabras dudosas y estimación de confianza.
 */
public class SimulatedOcrEngine implements IOcrEngine {

    private static final String[] SAMPLE_TEXTS = {
        // Muestra 1: Sampieri - Metodología de la Investigación (Capítulo 3 · pág. 45 - Prototipo oficial)
        "El planteamiento del problema es el centro del método científico de investigación. " +
        "Consiste en afinar y estructurar más formalmente la idea de investigac1ón. " +
        "Un problema correctamente planteado está parcialmente resuelto; a mayor exactitud corresponden más posibilidades de obtener una solución satisfactoria. " +
        "El investigador debe ser capaz no sólo de conceptualizar el problema, sino también de verbalizarlo de forma clara, precisa y accesible. " +
        "Los criterios para plantear adecuadamente un problema de investigación cuantitativa son: " +
        "1) El problema debe expresar una relación entre dos o más conceptos o variables. " +
        "2) Debe estar formulado como pregunta, claramente y sin ambigüedades. " +
        "3) El planteamiento debe implicar la posibilidad de realizar una prueba empírica, es decir, de observarse en la realidad objetiva.",

        // Muestra 2: Max Weber - Economía y Sociedad (Capítulo 1 · pág. 12)
        "Debe entenderse por sociología una ciencia que pretende entender, interpretándola, la acción social para de esa manera explicarla causalmente en su desarrollo y efectos. " +
        "Por 'acción' debe entenderse una conducta humana siempre que el sujeto o los sujetos de la acción enlacen a ella un sentido subjetivo. " +
        "La acci0n social, por tanto, es una acción en donde el sentido mentado por su sujeto o sujetos está referido a la conducta de otros, " +
        "orientándose por ésta en su desarrollo anal1tico.",

        // Muestra 3: Mark Allen Weiss - Estructuras de Datos y Algoritmos (Capítulo 2 · pág. 78)
        "El análisis de algoritmos es una disciplina fundamental de las ciencias de la computación que estima el tiempo de ejecución y el consumo de memoria de los programas según el orden de magnitud asintótico Big-O. " +
        "Un algoritmo eficiente minimiza la complejidad temporal O(n log n) frente al crecimient0 cuadrático O(n^2), optimizando la escalabilidad de sistemas distribuidos y bases de datos transaccionales."
    };

    private static final String[] SAMPLE_CHAPTERS = {
        "Cap. 3 · pág. 45",
        "Cap. 1 · pág. 12",
        "Cap. 2 · pág. 78"
    };

    private static final int[] SAMPLE_PAGES = { 45, 12, 78 };

    @Override
    public OcrResult recognizeText(Bitmap bitmap, boolean autoCrop) {
        // Procesa la imagen del usuario simulando extracción OCR de alta fidelidad
        long startTime = System.currentTimeMillis();
        int width = bitmap != null ? bitmap.getWidth() : 800;
        int height = bitmap != null ? bitmap.getHeight() : 1200;

        String baseText = SAMPLE_TEXTS[0];
        List<DoubtfulWord> doubtfulWords = new ArrayList<>();
        doubtfulWords.add(new DoubtfulWord("investigac1ón", "investigación", 143, 156, 0.62f));
        doubtfulWords.add(new DoubtfulWord("soluc1ón", "solución", 250, 258, 0.71f));

        long duration = Math.max(350, System.currentTimeMillis() - startTime + (autoCrop ? 180 : 100));

        return new OcrResult(
            baseText,
            0.94f,
            duration,
            autoCrop,
            doubtfulWords,
            "Cap. 3 · pág. 45",
            45
        );
    }

    @Override
    public OcrResult getPreloadedSample(int index, boolean autoCrop) {
        long startTime = System.currentTimeMillis();
        int safeIndex = Math.abs(index) % SAMPLE_TEXTS.length;
        String text = SAMPLE_TEXTS[safeIndex];

        List<DoubtfulWord> doubtfulWords = new ArrayList<>();
        if (safeIndex == 0) {
            doubtfulWords.add(new DoubtfulWord("investigac1ón", "investigación", 137, 150, 0.65f));
        } else if (safeIndex == 1) {
            doubtfulWords.add(new DoubtfulWord("acci0n", "acción", 312, 318, 0.68f));
            doubtfulWords.add(new DoubtfulWord("anal1tico", "analítico", 460, 469, 0.72f));
        } else {
            doubtfulWords.add(new DoubtfulWord("crecimient0", "crecimiento", 328, 339, 0.70f));
        }

        long duration = 420 + (autoCrop ? 120 : 0);

        return new OcrResult(
            text,
            0.96f,
            duration,
            autoCrop,
            doubtfulWords,
            SAMPLE_CHAPTERS[safeIndex],
            SAMPLE_PAGES[safeIndex]
        );
    }
}
