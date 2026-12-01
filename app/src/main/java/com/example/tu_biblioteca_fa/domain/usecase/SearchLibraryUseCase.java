package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

import java.util.List;

/**
 * Caso de uso para búsqueda inteligente en títulos, autores, capítulos y notas (Estrategia 3 Kano).
 */
public class SearchLibraryUseCase {
    private final ILibraryRepository repository;

    public SearchLibraryUseCase(ILibraryRepository repository) {
        this.repository = repository;
    }

    public List<Book> execute(String query) {
        if (query == null || query.trim().isEmpty()) {
            return repository.getAllBooks();
        }
        return repository.searchBooksAndNotes(query.trim());
    }
}
