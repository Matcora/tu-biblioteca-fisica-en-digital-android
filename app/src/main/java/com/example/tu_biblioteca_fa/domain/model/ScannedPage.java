package com.example.tu_biblioteca_fa.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad de dominio que representa una página digitalizada con su texto editable,
 * subrayados y notas asociadas.
 */
public class ScannedPage implements Serializable {
    private final String id;
    private final String bookId;
    private final String chapterTitle;
    private final int pageNumber;
    private String rawText;
    private String editedText;
    private String imageUri;
    private final long createdAt;
    private long updatedAt;
    private final List<Highlight> highlights;
    private final List<Note> notes;

    public ScannedPage(String id, String bookId, String chapterTitle, int pageNumber,
                       String rawText, String editedText, String imageUri,
                       long createdAt, long updatedAt) {
        this.id = id;
        this.bookId = bookId;
        this.chapterTitle = chapterTitle;
        this.pageNumber = pageNumber;
        this.rawText = rawText;
        this.editedText = editedText;
        this.imageUri = imageUri;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.highlights = new ArrayList<>();
        this.notes = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getBookId() {
        return bookId;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }

    public String getEditedText() {
        return editedText != null ? editedText : rawText;
    }

    public void setEditedText(String editedText) {
        this.editedText = editedText;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public List<Highlight> getHighlights() {
        return highlights;
    }

    public void setHighlights(List<Highlight> newHighlights) {
        this.highlights.clear();
        if (newHighlights != null) {
            this.highlights.addAll(newHighlights);
        }
    }

    public List<Note> getNotes() {
        return notes;
    }

    public void setNotes(List<Note> newNotes) {
        this.notes.clear();
        if (newNotes != null) {
            this.notes.addAll(newNotes);
        }
    }

    public void addHighlight(Highlight highlight) {
        if (highlight != null && !this.highlights.contains(highlight)) {
            this.highlights.add(highlight);
            this.updatedAt = System.currentTimeMillis();
        }
    }

    public void removeHighlight(String highlightId) {
        this.highlights.removeIf(h -> Objects.equals(h.getId(), highlightId));
        this.updatedAt = System.currentTimeMillis();
    }

    public void addNote(Note note) {
        if (note != null && !this.notes.contains(note)) {
            this.notes.add(note);
            this.updatedAt = System.currentTimeMillis();
        }
    }

    public void removeNote(String noteId) {
        this.notes.removeIf(n -> Objects.equals(n.getId(), noteId));
        this.updatedAt = System.currentTimeMillis();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ScannedPage that = (ScannedPage) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
