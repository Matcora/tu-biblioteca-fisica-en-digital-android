package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.BackupInfo;
import com.example.tu_biblioteca_fa.domain.repository.IBackupRepository;

/**
 * Caso de uso para obtener el estado del respaldo y estadísticas en tiempo real.
 */
public class GetBackupStatusUseCase {
    private final IBackupRepository backupRepository;

    public GetBackupStatusUseCase(IBackupRepository backupRepository) {
        this.backupRepository = backupRepository;
    }

    public BackupInfo execute() {
        return backupRepository.getBackupInfo();
    }
}
