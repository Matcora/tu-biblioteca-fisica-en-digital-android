package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

import java.util.List;

/**
 * Caso de uso para obtener libros según filtro (Todos, Favoritos, Recientes).
 */
public class GetBooksUseCase {
    public enum FilterType { ALL, FAVORITES, RECENT }

    private final ILibraryRepository repository;

    public GetBooksUseCase(ILibraryRepository repository) {
        this.repository = repository;
    }

    public List<Book> execute(FilterType filterType) {
        if (filterType == FilterType.FAVORITES) {
            return repository.getFavoriteBooks();
        } else if (filterType == FilterType.RECENT) {
            return repository.getRecentBooks();
        }
        return repository.getAllBooks();
    }
}
