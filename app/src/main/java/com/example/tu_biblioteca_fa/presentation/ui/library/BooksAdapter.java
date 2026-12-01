package com.example.tu_biblioteca_fa.presentation.ui.library;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.domain.model.Book;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador para mostrar la colección de libros, páginas y anotaciones en Mi Biblioteca.
 */
public class BooksAdapter extends RecyclerView.Adapter<BooksAdapter.BookViewHolder> {

    public interface OnBookClickListener {
        void onBookClick(Book book);
        void onFavoriteToggle(Book book);
    }

    private final List<Book> books = new ArrayList<>();
    private final OnBookClickListener clickListener;

    public BooksAdapter(OnBookClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setBooks(List<Book> newBooks) {
        this.books.clear();
        if (newBooks != null) {
            this.books.addAll(newBooks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText(book.getAuthor());
        holder.tvCategory.setText(book.getCategory());
        holder.tvHighlights.setText(book.getHighlightCount() + " subr.");
        holder.tvNotes.setText(book.getNoteCount() + (book.getNoteCount() == 1 ? " nota" : " notas"));
        holder.tvPageBadge.setText(book.getPageCount() + (book.getPageCount() == 1 ? " pág." : " págs."));

        if (book.isFavorite()) {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite);
            holder.btnFavorite.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_amber));
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border);
            holder.btnFavorite.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onBookClick(book);
            }
        });

        holder.btnFavorite.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onFavoriteToggle(book);
            }
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory;
        TextView tvTitle;
        TextView tvAuthor;
        TextView tvHighlights;
        TextView tvNotes;
        TextView tvPageBadge;
        ImageButton btnFavorite;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvBookCategory);
            tvTitle = itemView.findViewById(R.id.tvBookTitle);
            tvAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvHighlights = itemView.findViewById(R.id.tvBookHighlights);
            tvNotes = itemView.findViewById(R.id.tvBookNotes);
            tvPageBadge = itemView.findViewById(R.id.tvBookPageBadge);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}
