package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Estado global del subsistema de respaldo en la nube y métricas de seguridad.
 */
public class BackupInfo implements Serializable {
    private boolean isAutoBackupEnabled;
    private long lastBackupTimestamp;
    private boolean isUpToDate;
    private int totalNotes;
    private int totalHighlights;
    private int totalBooks;
    private int totalPages;
    private final List<BackupLog> history;

    public BackupInfo(boolean isAutoBackupEnabled, long lastBackupTimestamp, boolean isUpToDate,
                      int totalNotes, int totalHighlights, int totalBooks, int totalPages,
                      List<BackupLog> history) {
        this.isAutoBackupEnabled = isAutoBackupEnabled;
        this.lastBackupTimestamp = lastBackupTimestamp;
        this.isUpToDate = isUpToDate;
        this.totalNotes = totalNotes;
        this.totalHighlights = totalHighlights;
        this.totalBooks = totalBooks;
        this.totalPages = totalPages;
        this.history = history != null ? history : new ArrayList<>();
    }

    public boolean isAutoBackupEnabled() {
        return isAutoBackupEnabled;
    }

    public void setAutoBackupEnabled(boolean autoBackupEnabled) {
        isAutoBackupEnabled = autoBackupEnabled;
    }

    public long getLastBackupTimestamp() {
        return lastBackupTimestamp;
    }

    public void setLastBackupTimestamp(long lastBackupTimestamp) {
        this.lastBackupTimestamp = lastBackupTimestamp;
    }

    public boolean isUpToDate() {
        return isUpToDate;
    }

    public void setUpToDate(boolean upToDate) {
        isUpToDate = upToDate;
    }

    public int getTotalNotes() {
        return totalNotes;
    }

    public void setTotalNotes(int totalNotes) {
        this.totalNotes = totalNotes;
    }

    public int getTotalHighlights() {
        return totalHighlights;
    }

    public void setTotalHighlights(int totalHighlights) {
        this.totalHighlights = totalHighlights;
    }

    public int getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(int totalBooks) {
        this.totalBooks = totalBooks;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public List<BackupLog> getHistory() {
        return history;
    }
}
