package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;

/**
 * Caso de uso para restaurar la biblioteca y anotaciones desde la nube en otro dispositivo.
 */
public class RestoreBackupUseCase {
    private final IBackupRepository backupRepository;

    public RestoreBackupUseCase(IBackupRepository backupRepository) {
        this.backupRepository = backupRepository;
    }

    public boolean execute() {
        return backupRepository.restoreFromCloud();
    }
}
