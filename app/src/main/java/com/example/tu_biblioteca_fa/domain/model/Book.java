package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidad de dominio que representa un libro o documento dentro de la biblioteca.
 * Cumple con el principio de responsabilidad única (SRP).
 */
public class Book implements Serializable {
    private final String id;
    private final String title;
    private final String author;
    private final String category;
    private boolean isFavorite;
    private final long createdAt;
    private int pageCount;
    private int highlightCount;
    private int noteCount;

    public Book(String id, String title, String author, String category, boolean isFavorite,
                long createdAt, int pageCount, int highlightCount, int noteCount) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isFavorite = isFavorite;
        this.createdAt = createdAt;
        this.pageCount = pageCount;
        this.highlightCount = highlightCount;
        this.noteCount = noteCount;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public int getHighlightCount() {
        return highlightCount;
    }

    public void setHighlightCount(int highlightCount) {
        this.highlightCount = highlightCount;
    }

    public int getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(int noteCount) {
        this.noteCount = noteCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(id, book.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
