package com.example.tu_biblioteca_fa.di;

import android.content.Context;

import com.example.tu_biblioteca_fa.data.datasource.local.BackupLocalDataSource;
import com.example.tu_biblioteca_fa.data.datasource.local.LibraryDatabaseHelper;
import com.example.tu_biblioteca_fa.data.datasource.local.LibraryLocalDataSource;
import com.example.tu_biblioteca_fa.data.datasource.ocr.IOcrEngine;
import com.example.tu_biblioteca_fa.data.datasource.ocr.MlKitOcrEngine;
import com.example.tu_biblioteca_fa.data.datasource.remote.MockCloudBackupService;
import com.example.tu_biblioteca_fa.data.repository.BackupRepositoryImpl;
import com.example.tu_biblioteca_fa.data.repository.LibraryRepositoryImpl;
import com.example.tu_biblioteca_fa.data.repository.OcrRepositoryImpl;
import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;
import com.example.tu_biblioteca_fa.domain.repository.IOcrRepository;
import com.example.tu_biblioteca_fa.domain.usecase.*;

/**
 * Localizador de dependencias (Service Locator) centralizado para la arquitectura de la aplicación.
 * Garantiza inyección limpia sin acoplamiento duro ni dependencias externas pesadas.
 */
public class ServiceLocator {

    private static ServiceLocator instance;

    private final ILibraryRepository libraryRepository;
    private final IBackupRepository backupRepository;
    private final IOcrRepository ocrRepository;

    // Use cases
    private final GetBooksUseCase getBooksUseCase;
    private final SearchLibraryUseCase searchLibraryUseCase;
    private final GetPageUseCase getPageUseCase;
    private final SavePageUseCase savePageUseCase;
    private final AddHighlightUseCase addHighlightUseCase;
    private final AddNoteUseCase addNoteUseCase;
    private final DeleteNoteUseCase deleteNoteUseCase;
    private final PerformOcrUseCase performOcrUseCase;
    private final GenerateAiSummaryUseCase generateAiSummaryUseCase;
    private final GenerateConceptMapUseCase generateConceptMapUseCase;
    private final GetBackupStatusUseCase getBackupStatusUseCase;
    private final PerformBackupUseCase performBackupUseCase;
    private final RestoreBackupUseCase restoreBackupUseCase;
    private final ExportNotesUseCase exportNotesUseCase;

    private ServiceLocator(Context context) {
        Context appContext = context.getApplicationContext();
        LibraryDatabaseHelper dbHelper = new LibraryDatabaseHelper(appContext);
        LibraryLocalDataSource libraryLocal = new LibraryLocalDataSource(dbHelper);
        BackupLocalDataSource backupLocal = new BackupLocalDataSource(appContext, dbHelper);
        MockCloudBackupService cloudService = new MockCloudBackupService();
        IOcrEngine ocrEngine = new MlKitOcrEngine();

        this.libraryRepository = new LibraryRepositoryImpl(libraryLocal);
        this.backupRepository = new BackupRepositoryImpl(backupLocal, libraryLocal, cloudService);
        this.ocrRepository = new OcrRepositoryImpl(ocrEngine);

        this.getBooksUseCase = new GetBooksUseCase(libraryRepository);
        this.searchLibraryUseCase = new SearchLibraryUseCase(libraryRepository);
        this.getPageUseCase = new GetPageUseCase(libraryRepository);
        this.savePageUseCase = new SavePageUseCase(libraryRepository, backupRepository);
        this.addHighlightUseCase = new AddHighlightUseCase(libraryRepository, backupRepository);
        this.addNoteUseCase = new AddNoteUseCase(libraryRepository, backupRepository);
        this.deleteNoteUseCase = new DeleteNoteUseCase(libraryRepository, backupRepository);
        this.performOcrUseCase = new PerformOcrUseCase(ocrRepository);
        this.generateAiSummaryUseCase = new GenerateAiSummaryUseCase();
        this.generateConceptMapUseCase = new GenerateConceptMapUseCase();
        this.getBackupStatusUseCase = new GetBackupStatusUseCase(backupRepository);
        this.performBackupUseCase = new PerformBackupUseCase(backupRepository);
        this.restoreBackupUseCase = new RestoreBackupUseCase(backupRepository);
        this.exportNotesUseCase = new ExportNotesUseCase(backupRepository);
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new ServiceLocator(context);
        }
    }

    public static synchronized ServiceLocator getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ServiceLocator debe ser inicializado antes de su uso");
        }
        return instance;
    }

    public ILibraryRepository getLibraryRepository() {
        return libraryRepository;
    }

    public IBackupRepository getBackupRepository() {
        return backupRepository;
    }

    public IOcrRepository getOcrRepository() {
        return ocrRepository;
    }

    public GetBooksUseCase getGetBooksUseCase() {
        return getBooksUseCase;
    }

    public SearchLibraryUseCase getSearchLibraryUseCase() {
        return searchLibraryUseCase;
    }

    public GetPageUseCase getGetPageUseCase() {
        return getPageUseCase;
    }

    public SavePageUseCase getSavePageUseCase() {
        return savePageUseCase;
    }

    public AddHighlightUseCase getAddHighlightUseCase() {
        return addHighlightUseCase;
    }

    public AddNoteUseCase getAddNoteUseCase() {
        return addNoteUseCase;
    }

    public DeleteNoteUseCase getDeleteNoteUseCase() {
        return deleteNoteUseCase;
    }

    public PerformOcrUseCase getPerformOcrUseCase() {
        return performOcrUseCase;
    }

    public GenerateAiSummaryUseCase getGenerateAiSummaryUseCase() {
        return generateAiSummaryUseCase;
    }

    public GenerateConceptMapUseCase getGenerateConceptMapUseCase() {
        return generateConceptMapUseCase;
    }

    public GetBackupStatusUseCase getGetBackupStatusUseCase() {
        return getBackupStatusUseCase;
    }

    public PerformBackupUseCase getPerformBackupUseCase() {
        return performBackupUseCase;
    }

    public RestoreBackupUseCase getRestoreBackupUseCase() {
        return restoreBackupUseCase;
    }

    public ExportNotesUseCase getExportNotesUseCase() {
        return exportNotesUseCase;
    }
}
