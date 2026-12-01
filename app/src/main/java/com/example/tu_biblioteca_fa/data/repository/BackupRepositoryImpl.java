package com.example.tu_biblioteca_fa.data.repository;

import com.example.tu_biblioteca_fa.data.datasource.local.BackupLocalDataSource;
import com.example.tu_biblioteca_fa.data.datasource.local.LibraryLocalDataSource;
import com.example.tu_biblioteca_fa.data.datasource.remote.MockCloudBackupService;
import com.example.tu_biblioteca_fa.domain.model.BackupInfo;
import com.example.tu_biblioteca_fa.domain.model.BackupLog;
import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Implementación del repositorio de respaldo y sincronización.
 */
public class BackupRepositoryImpl implements IBackupRepository {

    private final BackupLocalDataSource backupDataSource;
    private final LibraryLocalDataSource libraryDataSource;
    private final MockCloudBackupService cloudService;

    public BackupRepositoryImpl(BackupLocalDataSource backupDataSource,
                                LibraryLocalDataSource libraryDataSource,
                                MockCloudBackupService cloudService) {
        this.backupDataSource = backupDataSource;
        this.libraryDataSource = libraryDataSource;
        this.cloudService = cloudService;
    }

    @Override
    public BackupInfo getBackupInfo() {
        int notes = libraryDataSource.getTotalNotesCount();
        int highlights = libraryDataSource.getTotalHighlightsCount();
        int books = libraryDataSource.getTotalBooksCount();
        int pages = libraryDataSource.getTotalPagesCount();

        boolean autoEnabled = backupDataSource.isAutoBackupEnabled();
        long lastTime = backupDataSource.getLastBackupTimestamp();
        List<BackupLog> history = backupDataSource.getBackupLogs();

        return new BackupInfo(autoEnabled, lastTime, true, notes, highlights, books, pages, history);
    }

    @Override
    public void setAutoBackupEnabled(boolean enabled) {
        backupDataSource.setAutoBackupEnabled(enabled);
        backupDataSource.logBackupEvent(
                enabled ? "Respaldo automático activado" : "Respaldo automático pausado",
                0, true, "SHA256:config_update"
        );
    }

    @Override
    public boolean performBackup(String triggerSource) {
        int notesCount = libraryDataSource.getTotalNotesCount();
        int hlCount = libraryDataSource.getTotalHighlightsCount();
        int itemsSynced = notesCount + hlCount;

        String payload = "{\"trigger\":\"" + triggerSource + "\",\"items\":" + itemsSynced + ",\"time\":" + System.currentTimeMillis() + "}";
        MockCloudBackupService.CloudSyncResult result = cloudService.uploadBackupSnapshot(payload);

        long now = System.currentTimeMillis();
        backupDataSource.setLastBackupTimestamp(now);
        backupDataSource.logBackupEvent(
                triggerSource != null ? triggerSource : "Sincronización manual en la nube",
                itemsSynced,
                result.success,
                result.integrityHash
        );
        return result.success;
    }

    @Override
    public boolean restoreFromCloud() {
        // Simulación de restauración íntegra desde la nube
        long now = System.currentTimeMillis();
        backupDataSource.setLastBackupTimestamp(now);
        backupDataSource.logBackupEvent(
                "Restauración completa desde la nube en nuevo dispositivo",
                libraryDataSource.getTotalNotesCount() + libraryDataSource.getTotalHighlightsCount(),
                true,
                "SHA256:restore_snapshot_verified"
        );
        return true;
    }

    @Override
    public String exportAllNotesToText() {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

        sb.append("=====================================================\n");
        sb.append("TU BIBLIOTECA FÍSICA EN DIGITAL - REPORTE DE ESTUDIO\n");
        sb.append("Fecha de exportación: ").append(sdf.format(new Date())).append("\n");
        sb.append("Uso Académico y Personal (Ley 23 de 1982 / Ley 1915)\n");
        sb.append("=====================================================\n\n");

        List<Book> books = libraryDataSource.getAllBooks();
        for (Book book : books) {
            sb.append("📚 LIBRO: ").append(book.getTitle()).append("\n");
            sb.append("👤 Autor: ").append(book.getAuthor()).append("\n");
            sb.append("🏷 Categoría: ").append(book.getCategory()).append("\n");
            sb.append("-----------------------------------------------------\n");

            List<ScannedPage> pages = libraryDataSource.getPagesForBook(book.getId());
            for (ScannedPage page : pages) {
                sb.append("\n  📄 ").append(page.getChapterTitle()).append(" (Pág. ").append(page.getPageNumber()).append(")\n");

                List<Highlight> highlights = page.getHighlights();
                if (!highlights.isEmpty()) {
                    sb.append("  [Subrayados]:\n");
                    for (Highlight hl : highlights) {
                        sb.append("   - \"").append(hl.getSelectedText().trim()).append("\"\n");
                    }
                }

                List<Note> notes = page.getNotes();
                if (!notes.isEmpty()) {
                    sb.append("  [Notas de estudio]:\n");
                    for (Note note : notes) {
                        sb.append("   • ").append(note.getContent().trim()).append("\n");
                    }
                }
            }
            sb.append("\n=====================================================\n\n");
        }

        return sb.toString();
    }

    @Override
    public List<BackupLog> getBackupHistory() {
        return backupDataSource.getBackupLogs();
    }
}
