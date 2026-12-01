package com.example.tu_biblioteca_fa.data.repository;

import com.example.tu_biblioteca_fa.data.datasource.local.LibraryLocalDataSource;
import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

import java.util.List;

/**
 * Implementación del repositorio de la biblioteca usando la fuente de datos local SQLite.
 */
public class LibraryRepositoryImpl implements ILibraryRepository {

    private final LibraryLocalDataSource localDataSource;

    public LibraryRepositoryImpl(LibraryLocalDataSource localDataSource) {
        this.localDataSource = localDataSource;
    }

    @Override
    public List<Book> getAllBooks() {
        return localDataSource.getAllBooks();
    }

    @Override
    public List<Book> searchBooksAndNotes(String query) {
        return localDataSource.searchBooksAndNotes(query);
    }

    @Override
    public List<Book> getFavoriteBooks() {
        return localDataSource.getFavoriteBooks();
    }

    @Override
    public List<Book> getRecentBooks() {
        return localDataSource.getRecentBooks();
    }

    @Override
    public Book getBookById(String bookId) {
        return localDataSource.getBookById(bookId);
    }

    @Override
    public void toggleBookFavorite(String bookId) {
        localDataSource.toggleBookFavorite(bookId);
    }

    @Override
    public List<ScannedPage> getPagesForBook(String bookId) {
        return localDataSource.getPagesForBook(bookId);
    }

    @Override
    public ScannedPage getPageById(String pageId) {
        return localDataSource.getPageById(pageId);
    }

    @Override
    public ScannedPage getDefaultOrLatestPage() {
        return localDataSource.getDefaultOrLatestPage();
    }

    @Override
    public void savePage(ScannedPage page) {
        localDataSource.savePage(page);
    }

    @Override
    public void updatePageText(String pageId, String newText) {
        localDataSource.updatePageText(pageId, newText);
    }

    @Override
    public void addHighlight(Highlight highlight) {
        localDataSource.addHighlight(highlight);
    }

    @Override
    public void removeHighlight(String highlightId) {
        localDataSource.removeHighlight(highlightId);
    }

    @Override
    public void addNote(Note note) {
        localDataSource.addNote(note);
    }

    @Override
    public void removeNote(String noteId) {
        localDataSource.removeNote(noteId);
    }

    @Override
    public int getTotalNotesCount() {
        return localDataSource.getTotalNotesCount();
    }

    @Override
    public int getTotalHighlightsCount() {
        return localDataSource.getTotalHighlightsCount();
    }

    @Override
    public int getTotalPagesCount() {
        return localDataSource.getTotalPagesCount();
    }

    @Override
    public int getTotalBooksCount() {
        return localDataSource.getTotalBooksCount();
    }
}
