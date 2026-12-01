package com.example.tu_biblioteca_fa.data.datasource.ocr;

import android.graphics.Bitmap;

import com.example.tu_biblioteca_fa.domain.model.DoubtfulWord;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Motor OCR real offline basado en Google ML Kit Text Recognition (modelo Latino integrado).
 * Procesa imágenes de cámara o galería directamente en el dispositivo sin requerir conexión a internet.
 */
public class MlKitOcrEngine implements IOcrEngine {

    private static final Pattern CHAPTER_PATTERN = Pattern.compile(
            "(?i)\\bcap(?:[ií]tulo|\\.)?\\s*(\\d{1,3}|[ivxlcdm]{1,6})\\b"
    );
    private static final Pattern PAGE_PATTERN = Pattern.compile(
            "(?i)\\b(?:p[aá]g(?:ina)?\\.?|p\\.)\\s*(\\d{1,4})\\b"
    );
    private static final Pattern MIXED_OCR_WORD_PATTERN = Pattern.compile(
            "\\b(?=[\\p{L}\\d]*\\p{L})(?=[\\p{L}\\d]*[015])[\\p{L}\\d]{4,}\\b"
    );

    private final TextRecognizer textRecognizer;
    private final SimulatedOcrEngine fallbackSampleEngine;

    public MlKitOcrEngine() {
        this.textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        this.fallbackSampleEngine = new SimulatedOcrEngine();
    }

    /**
     * Ejecuta reconocimiento óptico de caracteres real con ML Kit.
     * IMPORTANTE: debe invocarse desde un hilo de fondo (no desde el hilo principal de UI).
     */
    @Override
    public OcrResult recognizeText(Bitmap bitmap, boolean autoCrop) {
        long startTime = System.currentTimeMillis();
        if (bitmap == null) {
            return new OcrResult("", 0f, 0L, autoCrop, new ArrayList<>(), buildDefaultChapterTitle(1), 1);
        }

        try {
            InputImage inputImage = InputImage.fromBitmap(bitmap, 0);
            Text visionText = Tasks.await(textRecognizer.process(inputImage), 15, TimeUnit.SECONDS);

            String normalizedText = extractFormattedText(visionText);
            long durationMs = Math.max(1L, System.currentTimeMillis() - startTime);

            if (normalizedText.isEmpty()) {
                return new OcrResult("", 0f, durationMs, autoCrop, new ArrayList<>(), buildDefaultChapterTitle(1), 1);
            }

            float confidenceSum = 0f;
            int confidenceCount = 0;
            List<DoubtfulWord> doubtfulWords = new ArrayList<>();

            for (Text.TextBlock block : visionText.getTextBlocks()) {
                for (Text.Line line : block.getLines()) {
                    for (Text.Element element : line.getElements()) {
                        Float elemConf = element.getConfidence();
                        float c = (elemConf != null && elemConf > 0f && elemConf <= 1f) ? elemConf : 0.92f;
                        confidenceSum += c;
                        confidenceCount++;

                        String token = element.getText();
                        String suggested = suggestOcrCorrection(token);
                        if (suggested != null && !suggested.equals(token)) {
                            int idx = normalizedText.indexOf(token);
                            if (idx >= 0) {
                                doubtfulWords.add(new DoubtfulWord(
                                        token,
                                        suggested,
                                        idx,
                                        idx + token.length(),
                                        Math.min(c, 0.72f)
                                ));
                            }
                        }
                    }
                }
            }

            // Complementar detección de palabras con confusión OCR sobre el texto normalizado
            if (doubtfulWords.isEmpty()) {
                doubtfulWords.addAll(detectDoubtfulWordsInText(normalizedText));
            }

            float avgConfidence = confidenceCount > 0 ? (confidenceSum / confidenceCount) : 0.90f;
            int pageNumber = detectPageNumber(normalizedText);
            String chapterTitle = detectChapterTitle(normalizedText, pageNumber);

            return new OcrResult(
                    normalizedText,
                    avgConfidence,
                    durationMs,
                    autoCrop,
                    doubtfulWords,
                    chapterTitle,
                    pageNumber
            );
        } catch (Exception e) {
            long durationMs = Math.max(1L, System.currentTimeMillis() - startTime);
            return new OcrResult("", 0f, durationMs, autoCrop, new ArrayList<>(), buildDefaultChapterTitle(1), 1);
        }
    }

    @Override
    public OcrResult getPreloadedSample(int index, boolean autoCrop) {
        return fallbackSampleEngine.getPreloadedSample(index, autoCrop);
    }

    private String extractFormattedText(Text visionText) {
        if (visionText == null) return "";
        List<Text.TextBlock> blocks = visionText.getTextBlocks();
        if (blocks == null || blocks.isEmpty()) {
            return visionText.getText() != null ? visionText.getText().trim() : "";
        }

        StringBuilder result = new StringBuilder();
        for (Text.TextBlock block : blocks) {
            StringBuilder blockBuilder = new StringBuilder();
            for (Text.Line line : block.getLines()) {
                String lineText = line.getText() != null ? line.getText().trim() : "";
                if (lineText.isEmpty()) continue;

                if (blockBuilder.length() > 0) {
                    char lastChar = blockBuilder.charAt(blockBuilder.length() - 1);
                    if (lastChar == '-' && blockBuilder.length() > 1) {
                        // Unir palabras partidas por guion al final de línea del libro físico
                        blockBuilder.deleteCharAt(blockBuilder.length() - 1);
                    } else {
                        blockBuilder.append(' ');
                    }
                }
                blockBuilder.append(lineText);
            }

            String cleanedBlock = blockBuilder.toString().trim();
            if (!cleanedBlock.isEmpty()) {
                if (result.length() > 0) {
                    result.append("\n\n");
                }
                result.append(cleanedBlock);
            }
        }
        return result.toString().trim();
    }

    public static List<DoubtfulWord> detectDoubtfulWordsInText(String text) {
        List<DoubtfulWord> list = new ArrayList<>();
        if (text == null || text.isEmpty()) return list;

        Matcher matcher = MIXED_OCR_WORD_PATTERN.matcher(text);
        while (matcher.find()) {
            String word = matcher.group();
            String suggestion = suggestOcrCorrection(word);
            if (suggestion != null && !suggestion.equals(word)) {
                list.add(new DoubtfulWord(word, suggestion, matcher.start(), matcher.end(), 0.68f));
            }
        }
        return list;
    }

    public static String suggestOcrCorrection(String token) {
        if (token == null || token.length() < 4) return null;
        // Solo sugerir corrección cuando hay letras mezcladas con dígitos típicos de error OCR (0, 1, 5)
        // y evitar códigos técnicos conocidos como Big-O, O(n^2), ISO27001, SHA256, etc.
        if (token.matches("^[A-Z0-9_-]+$")) {
            return null;
        }
        boolean hasLetter = false;
        boolean hasConfusableDigit = false;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (Character.isLetter(ch)) {
                hasLetter = true;
            } else if (ch == '0' || ch == '1' || ch == '5') {
                hasConfusableDigit = true;
            } else if (Character.isDigit(ch)) {
                return null;
            }
        }
        if (!hasLetter || !hasConfusableDigit) {
            return null;
        }

        String candidate = token
                .replace('0', 'o')
                .replace('1', 'i')
                .replace('5', 's');
        return candidate.equals(token) ? null : candidate;
    }

    public static int detectPageNumber(String text) {
        if (text == null || text.isEmpty()) return 1;
        Matcher m = PAGE_PATTERN.matcher(text);
        if (m.find()) {
            try {
                int parsed = Integer.parseInt(m.group(1));
                if (parsed > 0 && parsed < 5000) return parsed;
            } catch (NumberFormatException ignored) {
                // fallback
            }
        }
        return 1;
    }

    public static String detectChapterTitle(String text, int pageNumber) {
        if (text != null && !text.isEmpty()) {
            Matcher m = CHAPTER_PATTERN.matcher(text);
            if (m.find()) {
                return "Cap. " + m.group(1) + " · pág. " + pageNumber;
            }
        }
        if (pageNumber > 1) {
            return "Escaneo OCR · pág. " + pageNumber;
        }
        return buildDefaultChapterTitle(pageNumber);
    }

    private static String buildDefaultChapterTitle(int pageNumber) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return "Escaneo · " + sdf.format(new Date()) + " (pág. " + pageNumber + ")";
    }
}
