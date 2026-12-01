package com.example.tu_biblioteca_fa.presentation.ui.editor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.domain.model.Note;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador para mostrar las notas marginales asociadas a la página actual.
 */
public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    public interface OnNoteDeleteListener {
        void onNoteDelete(Note note);
    }

    private final List<Note> notes = new ArrayList<>();
    private final OnNoteDeleteListener deleteListener;

    public NotesAdapter(OnNoteDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setNotes(List<Note> newNotes) {
        this.notes.clear();
        if (newNotes != null) {
            this.notes.addAll(newNotes);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.tvContent.setText(note.getContent());

        if (note.getQuoteAnchor() != null && !note.getQuoteAnchor().isEmpty()) {
            holder.tvAnchor.setText("Cita: \"" + note.getQuoteAnchor() + "\"");
            holder.tvAnchor.setVisibility(View.VISIBLE);
        } else {
            holder.tvAnchor.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onNoteDelete(note);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvContent;
        TextView tvAnchor;
        ImageButton btnDelete;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContent = itemView.findViewById(R.id.tvNoteContent);
            tvAnchor = itemView.findViewById(R.id.tvNoteAnchor);
            btnDelete = itemView.findViewById(R.id.btnDeleteNote);
        }
    }
}
