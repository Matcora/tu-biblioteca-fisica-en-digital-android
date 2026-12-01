package com.example.tu_biblioteca_fa.domain.repository;

import com.example.tu_biblioteca_fa.domain.model.BackupInfo;
import com.example.tu_biblioteca_fa.domain.model.BackupLog;

import java.util.List;

/**
 * Contrato de repositorio para el subsistema de respaldo automático, sincronización y restauración.
 */
public interface IBackupRepository {
    BackupInfo getBackupInfo();
    void setAutoBackupEnabled(boolean enabled);
    boolean performBackup(String triggerSource);
    boolean restoreFromCloud();
    String exportAllNotesToText();
    List<BackupLog> getBackupHistory();
}
