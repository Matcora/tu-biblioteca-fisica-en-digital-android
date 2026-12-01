package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidad de dominio que representa un subrayado sobre el texto de una página.
 */
public class Highlight implements Serializable {
    private final String id;
    private final String pageId;
    private final String selectedText;
    private final int startOffset;
    private final int endOffset;
    private final String colorHex;
    private final long createdAt;

    public Highlight(String id, String pageId, String selectedText, int startOffset,
                     int endOffset, String colorHex, long createdAt) {
        this.id = id;
        this.pageId = pageId;
        this.selectedText = selectedText;
        this.startOffset = startOffset;
        this.endOffset = endOffset;
        this.colorHex = colorHex;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getPageId() {
        return pageId;
    }

    public String getSelectedText() {
        return selectedText;
    }

    public int getStartOffset() {
        return startOffset;
    }

    public int getEndOffset() {
        return endOffset;
    }

    public String getColorHex() {
        return colorHex;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Highlight highlight = (Highlight) o;
        return Objects.equals(id, highlight.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
