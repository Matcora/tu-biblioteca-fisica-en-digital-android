package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

/**
 * Caso de uso para registrar una nueva nota marginal y garantizar su persistencia y respaldo.
 */
public class AddNoteUseCase {
    private final ILibraryRepository libraryRepository;
    private final IBackupRepository backupRepository;

    public AddNoteUseCase(ILibraryRepository libraryRepository, IBackupRepository backupRepository) {
        this.libraryRepository = libraryRepository;
        this.backupRepository = backupRepository;
    }

    public void execute(Note note) {
        if (note == null) return;
        libraryRepository.addNote(note);

        if (backupRepository != null && backupRepository.getBackupInfo().isAutoBackupEnabled()) {
            backupRepository.performBackup("Anotación guardada: \"" + truncate(note.getContent(), 25) + "\"");
        }
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }
}
