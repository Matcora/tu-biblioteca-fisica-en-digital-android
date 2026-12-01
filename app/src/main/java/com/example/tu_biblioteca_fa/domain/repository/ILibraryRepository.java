package com.example.tu_biblioteca_fa.domain.repository;

import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;

import java.util.List;

/**
 * Contrato de repositorio para operaciones sobre la biblioteca, libros, páginas y anotaciones.
 * Cumple con el Principio de Inversión de Dependencias (DIP) de SOLID.
 */
public interface ILibraryRepository {
    List<Book> getAllBooks();
    List<Book> searchBooksAndNotes(String query);
    List<Book> getFavoriteBooks();
    List<Book> getRecentBooks();
    Book getBookById(String bookId);
    void toggleBookFavorite(String bookId);
    
    List<ScannedPage> getPagesForBook(String bookId);
    ScannedPage getPageById(String pageId);
    ScannedPage getDefaultOrLatestPage();
    void savePage(ScannedPage page);
    void updatePageText(String pageId, String newText);

    void addHighlight(Highlight highlight);
    void removeHighlight(String highlightId);

    void addNote(Note note);
    void removeNote(String noteId);

    int getTotalNotesCount();
    int getTotalHighlightsCount();
    int getTotalPagesCount();
    int getTotalBooksCount();
}
