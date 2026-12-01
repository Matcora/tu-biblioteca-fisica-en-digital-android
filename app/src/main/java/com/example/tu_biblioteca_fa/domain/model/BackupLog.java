package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;

/**
 * Registro de un evento de respaldo en el historial de versiones (Estrategia 1 Kano).
 */
public class BackupLog implements Serializable {
    private final String id;
    private final long timestamp;
    private final String description;
    private final int itemsSynced;
    private final boolean successful;
    private final String securityHash; // Demuestra integridad ISO/IEC 27001

    public BackupLog(String id, long timestamp, String description, int itemsSynced, boolean successful, String securityHash) {
        this.id = id;
        this.timestamp = timestamp;
        this.description = description;
        this.itemsSynced = itemsSynced;
        this.successful = successful;
        this.securityHash = securityHash;
    }

    public String getId() {
        return id;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    public int getItemsSynced() {
        return itemsSynced;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getSecurityHash() {
        return securityHash;
    }
}
