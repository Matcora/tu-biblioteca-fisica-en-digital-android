package com.example.tu_biblioteca_fa.presentation.ui.editor;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tu_biblioteca_fa.MainActivity;
import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.data.datasource.ocr.MlKitOcrEngine;
import com.example.tu_biblioteca_fa.di.ServiceLocator;
import com.example.tu_biblioteca_fa.domain.model.ConceptMapData;
import com.example.tu_biblioteca_fa.domain.model.DoubtfulWord;
import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.usecase.AddHighlightUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.AddNoteUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.DeleteNoteUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.GenerateAiSummaryUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.GenerateConceptMapUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.GetPageUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.SavePageUseCase;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;
import java.util.UUID;

/**
 * Pantalla 2: Texto Editable, Subrayado por colores, Anotaciones y Funciones IA.
 */
public class EditorFragment extends Fragment implements TextToSpeech.OnInitListener {

    private static final String ARG_PAGE_ID = "arg_page_id";
    private static final String COLOR_AMBER = "#F7CC8D";
    private static final String COLOR_SAND = "#FBE4BA";
    private static final String COLOR_NAVY_SOFT = "#CEDCF0";

    private static final String[][] DOUBTFUL_DICTIONARY = new String[][]{
            {"investigac1ón", "investigación"},
            {"acci0n", "acción"},
            {"anal1tico", "analítico"},
            {"crecimient0", "crecimiento"},
            {"soluc1ón", "solución"}
    };

    private MaterialToolbar toolbar;
    private EditText etEditableText;
    private RecyclerView rvNotes;
    private NotesAdapter notesAdapter;
    private MaterialCardView cardAiSummary;
    private MaterialButton btnListen;
    private MaterialButton btnConceptMap;
    private MaterialButton btnHighlight;
    private MaterialButton btnAddNote;
    private MaterialButton btnCopy;
    private LinearLayout layoutDoubtful;
    private TextView tvDoubtfulWord;
    private MaterialButton btnQuickFix;
    private View colorSwatchAmber;
    private View colorSwatchSand;
    private View colorSwatchNavy;

    private GetPageUseCase getPageUseCase;
    private SavePageUseCase savePageUseCase;
    private AddHighlightUseCase addHighlightUseCase;
    private AddNoteUseCase addNoteUseCase;
    private DeleteNoteUseCase deleteNoteUseCase;
    private GenerateAiSummaryUseCase generateAiSummaryUseCase;
    private GenerateConceptMapUseCase generateConceptMapUseCase;

    private ScannedPage currentPage;
    private TextToSpeech tts;
    private boolean isTtsReady = false;
    private boolean isTtsPlaying = false;
    private boolean isUpdatingSpans = false;
    private boolean hasPendingTextSave = false;
    private String selectedHighlightColor = COLOR_AMBER;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable debouncedSaveRunnable = () -> {
        if (hasPendingTextSave && currentPage != null) {
            hasPendingTextSave = false;
            saveCurrentText();
        }
    };

    public static EditorFragment newInstance(String pageId) {
        EditorFragment fragment = new EditorFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PAGE_ID, pageId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_editor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ServiceLocator sl = ServiceLocator.getInstance();
        getPageUseCase = sl.getGetPageUseCase();
        savePageUseCase = sl.getSavePageUseCase();
        addHighlightUseCase = sl.getAddHighlightUseCase();
        addNoteUseCase = sl.getAddNoteUseCase();
        deleteNoteUseCase = sl.getDeleteNoteUseCase();
        generateAiSummaryUseCase = sl.getGenerateAiSummaryUseCase();
        generateConceptMapUseCase = sl.getGenerateConceptMapUseCase();

        toolbar = view.findViewById(R.id.toolbarEditor);
        etEditableText = view.findViewById(R.id.etEditableText);
        rvNotes = view.findViewById(R.id.rvNotes);
        cardAiSummary = view.findViewById(R.id.cardAiSummary);
        btnListen = view.findViewById(R.id.btnListen);
        btnConceptMap = view.findViewById(R.id.btnConceptMap);
        btnHighlight = view.findViewById(R.id.btnHighlight);
        btnAddNote = view.findViewById(R.id.btnAddNote);
        btnCopy = view.findViewById(R.id.btnCopy);
        layoutDoubtful = view.findViewById(R.id.layoutDoubtful);
        tvDoubtfulWord = view.findViewById(R.id.tvDoubtfulWord);
        btnQuickFix = view.findViewById(R.id.btnQuickFix);
        colorSwatchAmber = view.findViewById(R.id.colorSwatchAmber);
        colorSwatchSand = view.findViewById(R.id.colorSwatchSand);
        colorSwatchNavy = view.findViewById(R.id.colorSwatchNavy);

        tts = new TextToSpeech(requireContext().getApplicationContext(), this);

        setupRecyclerView();
        setupToolbar();
        setupColorSwatches();
        setupListeners();

        String pageId = getArguments() != null ? getArguments().getString(ARG_PAGE_ID) : null;
        loadPage(pageId);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToLibrary();
            }
        });
    }

    private void setupColorSwatches() {
        updateSwatchIndicators();
        colorSwatchAmber.setOnClickListener(v -> {
            selectedHighlightColor = COLOR_AMBER;
            updateSwatchIndicators();
            Toast.makeText(getContext(), "Subrayador: Ámbar", Toast.LENGTH_SHORT).show();
        });
        colorSwatchSand.setOnClickListener(v -> {
            selectedHighlightColor = COLOR_SAND;
            updateSwatchIndicators();
            Toast.makeText(getContext(), "Subrayador: Arena", Toast.LENGTH_SHORT).show();
        });
        colorSwatchNavy.setOnClickListener(v -> {
            selectedHighlightColor = COLOR_NAVY_SOFT;
            updateSwatchIndicators();
            Toast.makeText(getContext(), "Subrayador: Azul suave", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateSwatchIndicators() {
        colorSwatchAmber.setAlpha(COLOR_AMBER.equals(selectedHighlightColor) ? 1.0f : 0.45f);
        colorSwatchSand.setAlpha(COLOR_SAND.equals(selectedHighlightColor) ? 1.0f : 0.45f);
        colorSwatchNavy.setAlpha(COLOR_NAVY_SOFT.equals(selectedHighlightColor) ? 1.0f : 0.45f);

        colorSwatchAmber.setScaleX(COLOR_AMBER.equals(selectedHighlightColor) ? 1.15f : 0.95f);
        colorSwatchAmber.setScaleY(COLOR_AMBER.equals(selectedHighlightColor) ? 1.15f : 0.95f);
        colorSwatchSand.setScaleX(COLOR_SAND.equals(selectedHighlightColor) ? 1.15f : 0.95f);
        colorSwatchSand.setScaleY(COLOR_SAND.equals(selectedHighlightColor) ? 1.15f : 0.95f);
        colorSwatchNavy.setScaleX(COLOR_NAVY_SOFT.equals(selectedHighlightColor) ? 1.15f : 0.95f);
        colorSwatchNavy.setScaleY(COLOR_NAVY_SOFT.equals(selectedHighlightColor) ? 1.15f : 0.95f);
    }

    private void setupRecyclerView() {
        rvNotes.setLayoutManager(new LinearLayoutManager(getContext()));
        notesAdapter = new NotesAdapter(note -> {
            deleteNoteUseCase.execute(note.getId());
            if (currentPage != null) {
                currentPage.removeNote(note.getId());
                notesAdapter.setNotes(currentPage.getNotes());
            }
            Toast.makeText(getContext(), "Nota eliminada", Toast.LENGTH_SHORT).show();
        });
        rvNotes.setAdapter(notesAdapter);
    }

    private void loadPage(String pageId) {
        currentPage = getPageUseCase.execute(pageId);
        if (currentPage == null) return;

        toolbar.setTitle("< " + currentPage.getChapterTitle());
        renderHighlightedText(currentPage.getEditedText());
        notesAdapter.setNotes(currentPage.getNotes());
        checkDoubtfulWords(currentPage.getEditedText());
    }

    private void renderHighlightedText(String plainText) {
        if (plainText == null) return;

        int selStart = etEditableText.getSelectionStart();
        int selEnd = etEditableText.getSelectionEnd();

        SpannableString spannable = new SpannableString(plainText);
        if (currentPage != null && currentPage.getHighlights() != null) {
            for (Highlight hl : currentPage.getHighlights()) {
                if (hl.getSelectedText() == null || hl.getSelectedText().isEmpty()) continue;
                int start = plainText.indexOf(hl.getSelectedText());
                if (start >= 0) {
                    int end = Math.min(start + hl.getSelectedText().length(), plainText.length());
                    int colorInt = parseColorSafe(hl.getColorHex());
                    spannable.setSpan(
                            new BackgroundColorSpan(colorInt),
                            start,
                            end,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    );
                }
            }
        }

        isUpdatingSpans = true;
        etEditableText.setText(spannable);
        int maxLen = spannable.length();
        if (selStart >= 0 && selEnd >= 0 && selStart <= maxLen && selEnd <= maxLen) {
            etEditableText.setSelection(selStart, selEnd);
        }
        isUpdatingSpans = false;
    }

    private int parseColorSafe(String colorHex) {
        if (colorHex != null && !colorHex.isEmpty()) {
            try {
                // Mapear el antiguo amarillo al Ámbar del folleto
                if ("#FFF176".equalsIgnoreCase(colorHex)) {
                    return Color.parseColor(COLOR_AMBER);
                }
                return Color.parseColor(colorHex);
            } catch (IllegalArgumentException ignored) {
                // fallback
            }
        }
        return Color.parseColor(COLOR_AMBER);
    }

    private void checkDoubtfulWords(String text) {
        if (text == null) {
            layoutDoubtful.setVisibility(View.GONE);
            return;
        }
        for (String[] pair : DOUBTFUL_DICTIONARY) {
            String wrong = pair[0];
            String suggestion = pair[1];
            if (text.contains(wrong)) {
                bindDoubtfulWordFix(wrong, suggestion);
                return;
            }
        }

        // Detección dinámica sobre texto real extraído por ML Kit OCR
        java.util.List<DoubtfulWord> dynamicDoubtful = MlKitOcrEngine.detectDoubtfulWordsInText(text);
        if (!dynamicDoubtful.isEmpty()) {
            DoubtfulWord first = dynamicDoubtful.get(0);
            bindDoubtfulWordFix(first.getDetectedWord(), first.getSuggestion());
            return;
        }
        layoutDoubtful.setVisibility(View.GONE);
    }

    private void bindDoubtfulWordFix(String wrong, String suggestion) {
        layoutDoubtful.setVisibility(View.VISIBLE);
        tvDoubtfulWord.setText(getString(R.string.editor_doubtful_format, wrong, suggestion));
        btnQuickFix.setOnClickListener(v -> {
            String current = etEditableText.getText().toString();
            String corrected = current.replace(wrong, suggestion);
            if (currentPage != null) {
                currentPage.setEditedText(corrected);
            }
            renderHighlightedText(corrected);
            saveCurrentText();
            checkDoubtfulWords(corrected);
            Toast.makeText(getContext(), "Palabra corregida en un toque", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupListeners() {
        etEditableText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!isUpdatingSpans && currentPage != null) {
                    currentPage.setEditedText(s.toString());
                    hasPendingTextSave = true;
                    mainHandler.removeCallbacks(debouncedSaveRunnable);
                    mainHandler.postDelayed(debouncedSaveRunnable, 1000);
                }
            }
        });

        cardAiSummary.setOnClickListener(v -> showAiSummaryDialog());
        btnListen.setOnClickListener(v -> toggleTts());
        btnConceptMap.setOnClickListener(v -> showConceptMapDialog());
        btnHighlight.setOnClickListener(v -> applyHighlight());
        btnAddNote.setOnClickListener(v -> showAddNoteDialog());
        btnCopy.setOnClickListener(v -> copyTextToClipboard());
    }

    private void saveCurrentText() {
        if (currentPage == null) return;
        String text = etEditableText.getText().toString();
        currentPage.setEditedText(text);
        savePageUseCase.execute(currentPage);
    }

    private void applyHighlight() {
        String full = etEditableText.getText().toString();
        if (full.trim().isEmpty()) {
            Toast.makeText(getContext(), "No hay texto para subrayar", Toast.LENGTH_SHORT).show();
            return;
        }

        int start = etEditableText.getSelectionStart();
        int end = etEditableText.getSelectionEnd();
        if (start > end) {
            int tmp = start;
            start = end;
            end = tmp;
        }

        if (start < 0 || end <= start) {
            int dotIndex = full.indexOf('.');
            if (dotIndex > 0) {
                start = 0;
                end = dotIndex + 1;
            } else {
                start = 0;
                end = full.length();
            }
        }

        String selected = full.substring(start, end).trim();
        if (selected.isEmpty()) {
            Toast.makeText(getContext(), "Selecciona un fragmento de texto para subrayar", Toast.LENGTH_SHORT).show();
            return;
        }

        Highlight hl = new Highlight(
                UUID.randomUUID().toString(),
                currentPage != null ? currentPage.getId() : "page_default",
                selected,
                start,
                end,
                selectedHighlightColor,
                System.currentTimeMillis()
        );

        addHighlightUseCase.execute(hl);
        if (currentPage != null) {
            currentPage.setEditedText(full);
            currentPage.addHighlight(hl);
            renderHighlightedText(full);
        }

        Toast.makeText(getContext(), "Texto subrayado y respaldado en la nube", Toast.LENGTH_SHORT).show();
    }

    private void showAddNoteDialog() {
        if (!isAdded()) return;
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_note, null);
        TextView tvQuote = dialogView.findViewById(R.id.tvSelectedQuotePreview);
        EditText etNote = dialogView.findViewById(R.id.etNoteContent);

        int start = etEditableText.getSelectionStart();
        int end = etEditableText.getSelectionEnd();
        if (start > end) {
            int tmp = start;
            start = end;
            end = tmp;
        }
        final String anchor;
        if (start >= 0 && end > start) {
            anchor = etEditableText.getText().toString().substring(start, end).trim();
            tvQuote.setText("Cita: \"" + anchor + "\"");
            tvQuote.setVisibility(View.VISIBLE);
        } else {
            anchor = "Página general";
            tvQuote.setVisibility(View.GONE);
        }

        new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String content = etNote.getText().toString().trim();
                    if (!content.isEmpty() && currentPage != null) {
                        Note note = new Note(
                                UUID.randomUUID().toString(),
                                currentPage.getId(),
                                content,
                                anchor,
                                System.currentTimeMillis()
                        );
                        addNoteUseCase.execute(note);
                        currentPage.addNote(note);
                        notesAdapter.setNotes(currentPage.getNotes());
                        Toast.makeText(getContext(), "Anotación guardada y respaldada", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showAiSummaryDialog() {
        if (!isAdded()) return;
        String summary = generateAiSummaryUseCase.execute(currentPage);
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_ai_summary, null);
        TextView tvSummary = dialogView.findViewById(R.id.tvSummaryContent);
        tvSummary.setText(summary);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        dialogView.findViewById(R.id.btnCloseSummary).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnOkSummary).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnShareSummary).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "Resumen IA - Tu Biblioteca");
            intent.putExtra(Intent.EXTRA_TEXT, summary);
            try {
                startActivity(Intent.createChooser(intent, "Compartir Resumen IA"));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(getContext(), "No hay aplicación disponible para compartir", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showConceptMapDialog() {
        if (!isAdded()) return;
        ConceptMapData mapData = generateConceptMapUseCase.execute(currentPage);
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_concept_map, null);
        ConceptMapView mapCanvas = dialogView.findViewById(R.id.conceptMapView);
        TextView tvTitle = dialogView.findViewById(R.id.tvMapTitle);

        tvTitle.setText("Mapa Conceptual: " + (currentPage != null ? currentPage.getChapterTitle() : ""));
        mapCanvas.setMapData(mapData);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        dialogView.findViewById(R.id.btnCloseMap).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnDoneMap).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void toggleTts() {
        if (tts == null || !isTtsReady) {
            Toast.makeText(getContext(), "Motor de lectura en voz alta inicializando...", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isTtsPlaying) {
            tts.stop();
            resetTtsButtonState();
        } else {
            String textToSpeak = etEditableText.getText().toString();
            if (currentPage != null && !currentPage.getHighlights().isEmpty()) {
                StringBuilder sb = new StringBuilder("Leyendo citas y fragmentos subrayados: ");
                for (Highlight hl : currentPage.getHighlights()) {
                    sb.append(". ").append(hl.getSelectedText());
                }
                textToSpeak = sb.toString();
            }
            if (textToSpeak.trim().isEmpty()) {
                Toast.makeText(getContext(), "No hay texto para leer", Toast.LENGTH_SHORT).show();
                return;
            }
            tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "UTTERANCE_ID");
            isTtsPlaying = true;
            btnListen.setText(R.string.editor_btn_pause);
            btnListen.setIconResource(R.drawable.ic_check);
            Toast.makeText(getContext(), "Reproduciendo audio sobre lo subrayado", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetTtsButtonState() {
        isTtsPlaying = false;
        if (isAdded() && btnListen != null) {
            btnListen.setText(R.string.editor_btn_listen);
            btnListen.setIconResource(R.drawable.ic_listen);
        }
    }

    private void copyTextToClipboard() {
        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        String text = etEditableText.getText().toString();
        ClipData clip = ClipData.newPlainText("Lectura digitalizada", text);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getContext(), R.string.editor_copied_toast, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            isTtsReady = true;
            int langResult = tts.setLanguage(Locale.forLanguageTag("es-ES"));
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault());
            }
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String utteranceId) {}

                @Override
                public void onDone(String utteranceId) {
                    mainHandler.post(() -> resetTtsButtonState());
                }

                @Override
                public void onError(String utteranceId) {
                    mainHandler.post(() -> resetTtsButtonState());
                }
            });
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        mainHandler.removeCallbacks(debouncedSaveRunnable);
        if (hasPendingTextSave && currentPage != null) {
            hasPendingTextSave = false;
            saveCurrentText();
        }
        if (tts != null && isTtsPlaying) {
            tts.stop();
            resetTtsButtonState();
        }
    }

    @Override
    public void onDestroyView() {
        mainHandler.removeCallbacks(debouncedSaveRunnable);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
            isTtsReady = false;
        }
        super.onDestroyView();
    }
}
