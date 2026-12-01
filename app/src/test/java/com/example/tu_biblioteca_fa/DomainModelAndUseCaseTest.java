package com.example.tu_biblioteca_fa;

import com.example.tu_biblioteca_fa.data.datasource.ocr.MlKitOcrEngine;
import com.example.tu_biblioteca_fa.data.datasource.ocr.SimulatedOcrEngine;
import com.example.tu_biblioteca_fa.domain.model.BackupInfo;
import com.example.tu_biblioteca_fa.domain.model.BackupLog;
import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.model.ConceptMapData;
import com.example.tu_biblioteca_fa.domain.model.DoubtfulWord;
import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;
import com.example.tu_biblioteca_fa.domain.usecase.AddHighlightUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.AddNoteUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.DeleteNoteUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.GenerateAiSummaryUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.GenerateConceptMapUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.GetBooksUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.PerformBackupUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.RestoreBackupUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.SavePageUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.SearchLibraryUseCase;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Pruebas unitarias de la lógica de dominio y casos de uso (Clean Architecture).
 */
public class DomainModelAndUseCaseTest {

    private ILibraryRepository mockLibraryRepository;
    private IBackupRepository mockBackupRepository;
    private final List<String> backupTriggers = new ArrayList<>();
    private final List<Book> mockBooks = new ArrayList<>();
    private final List<Highlight> savedHighlights = new ArrayList<>();
    private final List<Note> savedNotes = new ArrayList<>();

    @Before
    public void setUp() {
        backupTriggers.clear();
        mockBooks.clear();
        savedHighlights.clear();
        savedNotes.clear();

        mockBooks.add(new Book("b1", "Metodología de la Investigación", "Sampieri", "Metodología", true, 1000L, 1, 2, 1));
        mockBooks.add(new Book("b2", "Economía y Sociedad", "Max Weber", "Sociología", false, 2000L, 1, 1, 1));
        mockBooks.add(new Book("b3", "Estructuras de Datos y Algoritmos", "Mark Allen Weiss", "Ingeniería", true, 3000L, 1, 1, 1));

        mockLibraryRepository = new ILibraryRepository() {
            @Override
            public List<Book> getAllBooks() {
                return new ArrayList<>(mockBooks);
            }

            @Override
            public List<Book> searchBooksAndNotes(String query) {
                List<Book> res = new ArrayList<>();
                for (Book b : mockBooks) {
                    if (b.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            b.getAuthor().toLowerCase().contains(query.toLowerCase())) {
                        res.add(b);
                    }
                }
                return res;
            }

            @Override
            public List<Book> getFavoriteBooks() {
                List<Book> favs = new ArrayList<>();
                for (Book b : mockBooks) {
                    if (b.isFavorite()) favs.add(b);
                }
                return favs;
            }

            @Override
            public List<Book> getRecentBooks() {
                return new ArrayList<>(mockBooks);
            }

            @Override
            public Book getBookById(String bookId) {
                return mockBooks.get(0);
            }

            @Override
            public void toggleBookFavorite(String bookId) {}

            @Override
            public List<ScannedPage> getPagesForBook(String bookId) {
                return Collections.emptyList();
            }

            @Override
            public ScannedPage getPageById(String pageId) {
                return null;
            }

            @Override
            public ScannedPage getDefaultOrLatestPage() {
                return null;
            }

            @Override
            public void savePage(ScannedPage page) {}

            @Override
            public void updatePageText(String pageId, String newText) {}

            @Override
            public void addHighlight(Highlight highlight) {
                savedHighlights.add(highlight);
            }

            @Override
            public void removeHighlight(String highlightId) {
                savedHighlights.removeIf(h -> h.getId().equals(highlightId));
            }

            @Override
            public void addNote(Note note) {
                savedNotes.add(note);
            }

            @Override
            public void removeNote(String noteId) {
                savedNotes.removeIf(n -> n.getId().equals(noteId));
            }

            @Override
            public int getTotalNotesCount() {
                return savedNotes.size();
            }

            @Override
            public int getTotalHighlightsCount() {
                return savedHighlights.size();
            }

            @Override
            public int getTotalPagesCount() {
                return 3;
            }

            @Override
            public int getTotalBooksCount() {
                return mockBooks.size();
            }
        };

        mockBackupRepository = new IBackupRepository() {
            private boolean autoEnabled = true;

            @Override
            public BackupInfo getBackupInfo() {
                return new BackupInfo(autoEnabled, System.currentTimeMillis(), true, savedNotes.size(), savedHighlights.size(), mockBooks.size(), 3, Collections.emptyList());
            }

            @Override
            public void setAutoBackupEnabled(boolean enabled) {
                autoEnabled = enabled;
            }

            @Override
            public boolean performBackup(String triggerSource) {
                backupTriggers.add(triggerSource);
                return true;
            }

            @Override
            public boolean restoreFromCloud() {
                return true;
            }

            @Override
            public String exportAllNotesToText() {
                return "Mock export";
            }

            @Override
            public List<BackupLog> getBackupHistory() {
                return Collections.emptyList();
            }
        };
    }

    @Test
    public void testGetBooksUseCase_FilterFavorites() {
        GetBooksUseCase useCase = new GetBooksUseCase(mockLibraryRepository);
        List<Book> favs = useCase.execute(GetBooksUseCase.FilterType.FAVORITES);

        assertEquals(2, favs.size());
        assertEquals("Metodología de la Investigación", favs.get(0).getTitle());
    }

    @Test
    public void testSearchLibraryUseCase() {
        SearchLibraryUseCase useCase = new SearchLibraryUseCase(mockLibraryRepository);
        List<Book> results = useCase.execute("Weber");

        assertEquals(1, results.size());
        assertEquals("Economía y Sociedad", results.get(0).getTitle());
    }

    @Test
    public void testSavePageUseCase_TriggersAutoBackup() {
        SavePageUseCase useCase = new SavePageUseCase(mockLibraryRepository, mockBackupRepository);
        ScannedPage page = new ScannedPage("p1", "b1", "Cap. 3 · pág. 45", 45, "Texto", "Texto", null, 0L, 0L);

        useCase.execute(page);

        assertEquals(1, backupTriggers.size());
        assertTrue(backupTriggers.get(0).contains("Auto-guardado"));
    }

    @Test
    public void testAddHighlightAndNote_TriggerAutoBackup() {
        AddHighlightUseCase hlUseCase = new AddHighlightUseCase(mockLibraryRepository, mockBackupRepository);
        AddNoteUseCase noteUseCase = new AddNoteUseCase(mockLibraryRepository, mockBackupRepository);
        DeleteNoteUseCase deleteUseCase = new DeleteNoteUseCase(mockLibraryRepository, mockBackupRepository);

        hlUseCase.execute(new Highlight("h1", "p1", "Idea clave", 0, 10, "#F7CC8D", 0L));
        noteUseCase.execute(new Note("n1", "p1", "Repasar", "Idea clave", 0L));
        assertEquals(1, savedHighlights.size());
        assertEquals(1, savedNotes.size());
        assertEquals(2, backupTriggers.size());

        deleteUseCase.execute("n1");
        assertEquals(0, savedNotes.size());
        assertEquals(3, backupTriggers.size());
    }

    @Test
    public void testManualBackupAndRestoreUseCases() {
        PerformBackupUseCase performUseCase = new PerformBackupUseCase(mockBackupRepository);
        RestoreBackupUseCase restoreUseCase = new RestoreBackupUseCase(mockBackupRepository);

        assertTrue(performUseCase.execute("Respaldo manual"));
        assertEquals(1, backupTriggers.size());
        assertTrue(restoreUseCase.execute());
    }

    @Test
    public void testGenerateAiSummaryUseCase_IncludesHighlightsAndNotes() {
        GenerateAiSummaryUseCase useCase = new GenerateAiSummaryUseCase();
        ScannedPage page = new ScannedPage("p1", "b1", "Cap. 3 · pág. 45", 45, "Texto base", "Texto editado", null, 0L, 0L);
        page.addHighlight(new Highlight("h1", "p1", "El método científico", 0, 10, "#F7CC8D", 0L));
        page.addNote(new Note("n1", "p1", "Repasar para el parcial", "El método", 0L));

        String summary = useCase.execute(page);

        assertNotNull(summary);
        assertTrue(summary.contains("RESUMEN GENERADO POR IA"));
        assertTrue(summary.contains("El método científico"));
        assertTrue(summary.contains("Repasar para el parcial"));
    }

    @Test
    public void testGenerateConceptMapUseCase_BuildsNodesForAllTopics() {
        GenerateConceptMapUseCase useCase = new GenerateConceptMapUseCase();

        ScannedPage sampieri = new ScannedPage("p1", "b1", "Cap. 3 · pág. 45", 45, "", "El planteamiento del problema", null, 0L, 0L);
        ConceptMapData map1 = useCase.execute(sampieri);
        assertEquals("Planteamiento del Problema", map1.findNodeById("n1").getLabel());

        ScannedPage weiss = new ScannedPage("p3", "b3", "Cap. 2 · pág. 78", 78, "", "El análisis de algoritmos Big-O", null, 0L, 0L);
        ConceptMapData map3 = useCase.execute(weiss);
        assertEquals("Análisis de Algoritmos", map3.findNodeById("n1").getLabel());
    }

    @Test
    public void testSimulatedOcrEngine_ReturnsDoubtfulWordsForAllSamples() {
        SimulatedOcrEngine ocr = new SimulatedOcrEngine();

        OcrResult r0 = ocr.getPreloadedSample(0, true);
        assertTrue(r0.getAverageConfidence() > 0.90f);
        assertTrue(r0.isAutoCropApplied());
        assertEquals("investigac1ón", r0.getDoubtfulWords().get(0).getDetectedWord());

        OcrResult r1 = ocr.getPreloadedSample(1, true);
        assertEquals("acci0n", r1.getDoubtfulWords().get(0).getDetectedWord());

        OcrResult r2 = ocr.getPreloadedSample(2, false);
        assertEquals("crecimient0", r2.getDoubtfulWords().get(0).getDetectedWord());
    }

    @Test
    public void testMlKitOcrAnalyzers_ExtractMetadataAndDoubtfulWords() {
        String scanned = "Capítulo 4 · pág. 112\nLa fotosíntes1s transforma energía luminosa en energía qu1mica.";
        assertEquals(112, MlKitOcrEngine.detectPageNumber(scanned));
        assertEquals("Cap. 4 · pág. 112", MlKitOcrEngine.detectChapterTitle(scanned, 112));

        List<DoubtfulWord> doubtful = MlKitOcrEngine.detectDoubtfulWordsInText(scanned);
        assertEquals(2, doubtful.size());
        assertEquals("fotosíntes1s", doubtful.get(0).getDetectedWord());
        assertEquals("fotosíntesis", doubtful.get(0).getSuggestion());
        assertEquals("qu1mica", doubtful.get(1).getDetectedWord());
        assertEquals("quimica", doubtful.get(1).getSuggestion());
    }

    @Test
    public void testGenerateAiSummaryAndConceptMap_WorkOnArbitraryScannedOcrText() {
        ScannedPage customPage = new ScannedPage(
                "p_custom",
                "b1",
                "Cap. 5 · pág. 90",
                90,
                "La fotosíntesis permite que las plantas conviertan energía solar en nutrientes esenciales. La fotosíntesis sostiene los ecosistemas terrestres.",
                "La fotosíntesis permite que las plantas conviertan energía solar en nutrientes esenciales. La fotosíntesis sostiene los ecosistemas terrestres.",
                "content://media/external/images/media/42",
                0L,
                0L
        );

        GenerateAiSummaryUseCase summaryUseCase = new GenerateAiSummaryUseCase();
        String summary = summaryUseCase.execute(customPage);
        assertTrue(summary.contains("fotosíntesis"));

        GenerateConceptMapUseCase mapUseCase = new GenerateConceptMapUseCase();
        ConceptMapData mapData = mapUseCase.execute(customPage);
        assertEquals(4, mapData.getNodes().size());
        assertEquals("Fotosíntesis", mapData.findNodeById("n1").getLabel());
    }
}
