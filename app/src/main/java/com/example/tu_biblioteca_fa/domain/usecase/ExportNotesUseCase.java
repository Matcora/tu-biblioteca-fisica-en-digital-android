package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;

/**
 * Caso de uso para exportar todas las notas y citas estructuradas en texto plano/Markdown.
 */
public class ExportNotesUseCase {
    private final IBackupRepository backupRepository;

    public ExportNotesUseCase(IBackupRepository backupRepository) {
        this.backupRepository = backupRepository;
    }

    public String execute() {
        return backupRepository.exportAllNotesToText();
    }
}
