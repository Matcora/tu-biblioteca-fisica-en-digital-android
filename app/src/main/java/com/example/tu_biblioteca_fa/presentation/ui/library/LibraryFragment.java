package com.example.tu_biblioteca_fa.presentation.ui.library;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tu_biblioteca_fa.MainActivity;
import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.di.ServiceLocator;
import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;
import com.example.tu_biblioteca_fa.domain.usecase.GetBooksUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.SearchLibraryUseCase;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/**
 * Pantalla 3: Mi Biblioteca.
 * Permite buscar libros y anotaciones, filtrar por favoritos/recientes y abrir lecturas.
 */
public class LibraryFragment extends Fragment {

    private EditText etSearch;
    private ChipGroup chipGroupFilters;
    private RecyclerView rvBooks;
    private TextView tvEmptyLibrary;
    private BooksAdapter booksAdapter;

    private GetBooksUseCase getBooksUseCase;
    private SearchLibraryUseCase searchLibraryUseCase;
    private GetBooksUseCase.FilterType currentFilter = GetBooksUseCase.FilterType.ALL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_library, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ServiceLocator sl = ServiceLocator.getInstance();
        getBooksUseCase = sl.getGetBooksUseCase();
        searchLibraryUseCase = sl.getSearchLibraryUseCase();

        etSearch = view.findViewById(R.id.etSearch);
        chipGroupFilters = view.findViewById(R.id.chipGroupFilters);
        rvBooks = view.findViewById(R.id.rvBooks);
        tvEmptyLibrary = view.findViewById(R.id.tvEmptyLibrary);

        setupRecyclerView();
        setupFilters();
        setupSearch();

        refreshVisibleList();
    }

    private void setupRecyclerView() {
        rvBooks.setLayoutManager(new LinearLayoutManager(getContext()));
        booksAdapter = new BooksAdapter(new BooksAdapter.OnBookClickListener() {
            @Override
            public void onBookClick(Book book) {
                ServiceLocator sl = ServiceLocator.getInstance();
                List<ScannedPage> pages = sl.getLibraryRepository().getPagesForBook(book.getId());
                String pageId = (pages != null && !pages.isEmpty()) ? pages.get(0).getId() : null;

                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToEditor(pageId);
                }
            }

            @Override
            public void onFavoriteToggle(Book book) {
                ServiceLocator.getInstance().getLibraryRepository().toggleBookFavorite(book.getId());
                book.setFavorite(!book.isFavorite());
                refreshVisibleList();
                Toast.makeText(getContext(), book.isFavorite() ? "Añadido a Favoritos" : "Eliminado de Favoritos", Toast.LENGTH_SHORT).show();
            }
        });
        rvBooks.setAdapter(booksAdapter);
    }

    private void setupFilters() {
        chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipFavorites) {
                currentFilter = GetBooksUseCase.FilterType.FAVORITES;
            } else if (checkedId == R.id.chipRecent) {
                currentFilter = GetBooksUseCase.FilterType.RECENT;
            } else {
                currentFilter = GetBooksUseCase.FilterType.ALL;
            }
            refreshVisibleList();
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshVisibleList();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void refreshVisibleList() {
        String query = etSearch != null ? etSearch.getText().toString().trim() : "";
        List<Book> books = query.isEmpty()
                ? getBooksUseCase.execute(currentFilter)
                : searchLibraryUseCase.execute(query);
        updateList(books);
    }

    private void updateList(List<Book> books) {
        if (books == null || books.isEmpty()) {
            rvBooks.setVisibility(View.GONE);
            tvEmptyLibrary.setVisibility(View.VISIBLE);
        } else {
            rvBooks.setVisibility(View.VISIBLE);
            tvEmptyLibrary.setVisibility(View.GONE);
            booksAdapter.setBooks(books);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshVisibleList();
    }
}
