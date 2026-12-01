package com.example.tu_biblioteca_fa.domain.usecase;

import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.repository.ILibraryRepository;

/**
 * Caso de uso para obtener una página específica o la más reciente.
 */
public class GetPageUseCase {
    private final ILibraryRepository repository;

    public GetPageUseCase(ILibraryRepository repository) {
        this.repository = repository;
    }

    public ScannedPage execute(String pageId) {
        if (pageId == null || pageId.isEmpty()) {
            return repository.getDefaultOrLatestPage();
        }
        ScannedPage page = repository.getPageById(pageId);
        return page != null ? page : repository.getDefaultOrLatestPage();
    }
}
