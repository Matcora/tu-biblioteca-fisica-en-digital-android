package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

/**
 * Caso de uso para guardar o actualizar una página y activar el respaldo automático si aplica.
 */
public class SavePageUseCase {
    private final ILibraryRepository libraryRepository;
    private final IBackupRepository backupRepository;

    public SavePageUseCase(ILibraryRepository libraryRepository, IBackupRepository backupRepository) {
        this.libraryRepository = libraryRepository;
        this.backupRepository = backupRepository;
    }

    public void execute(ScannedPage page) {
        if (page == null) return;
        libraryRepository.savePage(page);

        // Promesa de respaldo automático (Estrategia 1 Kano)
        if (backupRepository != null && backupRepository.getBackupInfo().isAutoBackupEnabled()) {
            backupRepository.performBackup("Auto-guardado de página: " + page.getChapterTitle());
        }
    }
}
