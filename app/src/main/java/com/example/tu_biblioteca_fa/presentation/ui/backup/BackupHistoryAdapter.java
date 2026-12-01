package com.example.tu_biblioteca_fa.presentation.ui.backup;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.domain.model.BackupLog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adaptador para mostrar el historial de respaldos y bitácora de sincronización en la nube.
 */
public class BackupHistoryAdapter extends RecyclerView.Adapter<BackupHistoryAdapter.LogViewHolder> {

    private final List<BackupLog> logs = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());

    public void setLogs(List<BackupLog> newLogs) {
        this.logs.clear();
        if (newLogs != null) {
            this.logs.addAll(newLogs);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_backup_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        BackupLog log = logs.get(position);
        holder.tvDescription.setText(log.getDescription());
        holder.tvDate.setText(dateFormat.format(new Date(log.getTimestamp())));

        String hash = log.getSecurityHash();
        if (hash != null && hash.length() > 22) {
            hash = hash.substring(0, 20) + "...";
        }
        holder.tvHash.setText(hash + " • AES-256");
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvDescription;
        TextView tvDate;
        TextView tvHash;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescription = itemView.findViewById(R.id.tvLogDescription);
            tvDate = itemView.findViewById(R.id.tvLogDate);
            tvHash = itemView.findViewById(R.id.tvLogHash);
        }
    }
}
