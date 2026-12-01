package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidad de dominio que representa una anotación o nota marginal asociada a una página o cita.
 */
public class Note implements Serializable {
    private final String id;
    private final String pageId;
    private final String content;
    private final String quoteAnchor;
    private final long createdAt;

    public Note(String id, String pageId, String content, String quoteAnchor, long createdAt) {
        this.id = id;
        this.pageId = pageId;
        this.content = content;
        this.quoteAnchor = quoteAnchor;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getPageId() {
        return pageId;
    }

    public String getContent() {
        return content;
    }

    public String getQuoteAnchor() {
        return quoteAnchor;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        return Objects.equals(id, note.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
