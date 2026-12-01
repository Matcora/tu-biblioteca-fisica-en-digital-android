package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

/**
 * Caso de uso para añadir un subrayado al texto y disparar el respaldo de confianza.
 */
public class AddHighlightUseCase {
    private final ILibraryRepository libraryRepository;
    private final IBackupRepository backupRepository;

    public AddHighlightUseCase(ILibraryRepository libraryRepository, IBackupRepository backupRepository) {
        this.libraryRepository = libraryRepository;
        this.backupRepository = backupRepository;
    }

    public void execute(Highlight highlight) {
        if (highlight == null) return;
        libraryRepository.addHighlight(highlight);

        if (backupRepository != null && backupRepository.getBackupInfo().isAutoBackupEnabled()) {
            backupRepository.performBackup("Nuevo subrayado: \"" + truncate(highlight.getSelectedText(), 25) + "\"");
        }
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }
}
