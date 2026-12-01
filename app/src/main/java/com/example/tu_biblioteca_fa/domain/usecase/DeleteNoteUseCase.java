package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

/**
 * Caso de uso para eliminar una nota.
 */
public class DeleteNoteUseCase {
    private final ILibraryRepository libraryRepository;
    private final IBackupRepository backupRepository;

    public DeleteNoteUseCase(ILibraryRepository libraryRepository, IBackupRepository backupRepository) {
        this.libraryRepository = libraryRepository;
        this.backupRepository = backupRepository;
    }

    public void execute(String noteId) {
        if (noteId == null) return;
        libraryRepository.removeNote(noteId);

        if (backupRepository != null && backupRepository.getBackupInfo().isAutoBackupEnabled()) {
            backupRepository.performBackup("Eliminación de anotación");
        }
    }
}
