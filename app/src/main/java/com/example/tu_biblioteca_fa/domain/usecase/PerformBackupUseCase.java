package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;

/**
 * Caso de uso para ejecutar un respaldo manual o automático a la nube.
 */
public class PerformBackupUseCase {
    private final IBackupRepository backupRepository;

    public PerformBackupUseCase(IBackupRepository backupRepository) {
        this.backupRepository = backupRepository;
    }

    public boolean execute(String triggerSource) {
        return backupRepository.performBackup(triggerSource);
    }
}
