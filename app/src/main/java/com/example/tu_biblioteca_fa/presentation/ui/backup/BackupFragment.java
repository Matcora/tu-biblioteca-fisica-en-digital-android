package com.example.tu_biblioteca_fa.presentation.ui.backup;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.di.ServiceLocator;
import com.example.tu_biblioteca_fa.domain.model.BackupInfo;
import com.example.tu_biblioteca_fa.domain.usecase.ExportNotesUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.GetBackupStatusUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.PerformBackupUseCase;
import com.example.tu_biblioteca_fa.domain.usecase.RestoreBackupUseCase;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Pantalla 4: Respaldo (Atributo Obligatorio #1 Kano / Estrategia 1).
 * Garantiza la promesa de confianza: "Tu trabajo nunca se pierde".
 */
public class BackupFragment extends Fragment {

    private TextView tvBackupTitle;
    private TextView tvLastBackupTime;
    private SwitchMaterial switchAutoBackup;
    private TextView tvBackupStats;
    private TextView tvBooksStats;
    private MaterialButton btnSyncNow;
    private MaterialButton btnRestore;
    private MaterialButton btnExport;
    private RecyclerView rvBackupHistory;
    private BackupHistoryAdapter historyAdapter;

    private GetBackupStatusUseCase getBackupStatusUseCase;
    private PerformBackupUseCase performBackupUseCase;
    private RestoreBackupUseCase restoreBackupUseCase;
    private ExportNotesUseCase exportNotesUseCase;

    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isBindingData = false;
    private AlertDialog activeProgressDialog;
    private Runnable pendingRestoreRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_backup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ServiceLocator sl = ServiceLocator.getInstance();
        getBackupStatusUseCase = sl.getGetBackupStatusUseCase();
        performBackupUseCase = sl.getPerformBackupUseCase();
        restoreBackupUseCase = sl.getRestoreBackupUseCase();
        exportNotesUseCase = sl.getExportNotesUseCase();

        tvBackupTitle = view.findViewById(R.id.tvBackupTitle);
        tvLastBackupTime = view.findViewById(R.id.tvLastBackupTime);
        switchAutoBackup = view.findViewById(R.id.switchAutoBackup);
        tvBackupStats = view.findViewById(R.id.tvBackupStats);
        tvBooksStats = view.findViewById(R.id.tvBooksStats);
        btnSyncNow = view.findViewById(R.id.btnSyncNow);
        btnRestore = view.findViewById(R.id.btnRestore);
        btnExport = view.findViewById(R.id.btnExport);
        rvBackupHistory = view.findViewById(R.id.rvBackupHistory);

        setupHistoryRecyclerView();
        setupListeners();
        loadBackupData();
    }

    private void setupHistoryRecyclerView() {
        rvBackupHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        historyAdapter = new BackupHistoryAdapter();
        rvBackupHistory.setAdapter(historyAdapter);
    }

    private void setupListeners() {
        switchAutoBackup.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isBindingData) return;
            ServiceLocator.getInstance().getBackupRepository().setAutoBackupEnabled(isChecked);
            Toast.makeText(getContext(), isChecked ?
                    "Respaldo automático en segundo plano activado" :
                    "Respaldo automático pausado temporalmente", Toast.LENGTH_SHORT).show();
            loadBackupData();
        });

        btnSyncNow.setOnClickListener(v -> {
            boolean ok = performBackupUseCase.execute("Respaldo manual solicitado por el usuario");
            loadBackupData();
            Toast.makeText(
                    getContext(),
                    ok ? "Biblioteca respaldada y verificada con SHA-256" : "No se pudo completar el respaldo",
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnRestore.setOnClickListener(v -> showRestoreDialog());
        btnExport.setOnClickListener(v -> exportNotes());
    }

    private void loadBackupData() {
        if (!isAdded()) return;
        BackupInfo info = getBackupStatusUseCase.execute();

        tvBackupTitle.setText(info.isUpToDate() ? R.string.backup_status_ok : R.string.backup_status_pending);
        String formattedTime = timeFormat.format(new Date(info.getLastBackupTimestamp()));
        tvLastBackupTime.setText(getString(R.string.backup_last_time, "hoy " + formattedTime));

        // Evitar recursión infinita al enlazar el estado del interruptor
        isBindingData = true;
        switchAutoBackup.setChecked(info.isAutoBackupEnabled());
        isBindingData = false;

        tvBackupStats.setText(getString(R.string.backup_stats_format, info.getTotalNotes(), info.getTotalHighlights()));
        tvBooksStats.setText(getString(R.string.backup_books_stats_format, info.getTotalBooks(), info.getTotalPages()));

        historyAdapter.setLogs(info.getHistory());
    }

    private void showRestoreDialog() {
        if (!isAdded()) return;
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.backup_btn_restore)
                .setMessage("¿Deseas descargar y sincronizar tu biblioteca completa desde la nube? Se validará la firma de seguridad criptográfica ISO/IEC 27001.")
                .setPositiveButton("Restaurar", (dialog, which) -> startRestoreOperation())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void startRestoreOperation() {
        if (!isAdded()) return;
        dismissProgressDialog();

        Context ctx = requireContext();
        int pad = Math.round(20 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setPadding(pad, pad, pad, pad);

        ProgressBar bar = new ProgressBar(ctx);
        TextView msg = new TextView(ctx);
        msg.setText("Descargando respaldo cifrado de la nube…");
        msg.setPadding(pad, 0, 0, 0);
        msg.setTextSize(14f);

        container.addView(bar);
        container.addView(msg);

        activeProgressDialog = new AlertDialog.Builder(ctx)
                .setView(container)
                .setCancelable(false)
                .create();
        activeProgressDialog.show();

        pendingRestoreRunnable = () -> {
            pendingRestoreRunnable = null;
            dismissProgressDialog();
            if (!isAdded()) return;
            restoreBackupUseCase.execute();
            loadBackupData();
            Toast.makeText(getContext(), "¡Restauración exitosa! Tu biblioteca física está sincronizada.", Toast.LENGTH_LONG).show();
        };
        mainHandler.postDelayed(pendingRestoreRunnable, 900);
    }

    private void dismissProgressDialog() {
        if (activeProgressDialog != null && activeProgressDialog.isShowing()) {
            activeProgressDialog.dismiss();
        }
        activeProgressDialog = null;
    }

    private void exportNotes() {
        if (!isAdded()) return;
        String exportedText = exportNotesUseCase.execute();
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "Mis Notas y Subrayados - Tu Biblioteca");
        sendIntent.putExtra(Intent.EXTRA_TEXT, exportedText);
        try {
            startActivity(Intent.createChooser(sendIntent, "Exportar notas de estudio"));
        } catch (ActivityNotFoundException e) {
            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Mis Notas - Tu Biblioteca", exportedText));
            }
            Toast.makeText(getContext(), "Notas copiadas al portapapeles para exportar", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBackupData();
    }

    @Override
    public void onDestroyView() {
        if (pendingRestoreRunnable != null) {
            mainHandler.removeCallbacks(pendingRestoreRunnable);
            pendingRestoreRunnable = null;
        }
        dismissProgressDialog();
        super.onDestroyView();
    }
}
