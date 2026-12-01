package com.example.tu_biblioteca_fa;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;

import com.example.tu_biblioteca_fa.di.ServiceLocator;
import com.example.tu_biblioteca_fa.presentation.ui.backup.BackupFragment;
import com.example.tu_biblioteca_fa.presentation.ui.editor.EditorFragment;
import com.example.tu_biblioteca_fa.presentation.ui.library.LibraryFragment;
import com.example.tu_biblioteca_fa.presentation.ui.scan.ScanFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Actividad principal y punto de entrada de la aplicación.
 * Coordina la navegación fluida entre las 4 pantallas del prototipo funcional:
 * 1. Escanear (Foto a Texto)
 * 2. Texto Editable & IA (Subrayado, Notas, Resumen IA, Audio, Mapa Conceptual)
 * 3. Mi Biblioteca (Búsqueda, Filtros y Sincronización)
 * 4. Respaldo (Nube, Sincronización Automática, Restauración y Exportación)
 */
public class MainActivity extends AppCompatActivity {

    private static final String STATE_LAST_PAGE_ID = "state_last_page_id";

    private BottomNavigationView bottomNavigationView;
    private boolean isProgrammaticNavigation = false;
    private String lastOpenedPageId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        // Iconos claros en barra de estado sobre encabezado Azul Marino (#10264A)
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);

        // Inicializar contenedor de dependencias (Service Locator)
        ServiceLocator.init(this);

        View rootView = findViewById(R.id.main);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            bottomNavigationView.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            lastOpenedPageId = savedInstanceState.getString(STATE_LAST_PAGE_ID);
        }

        setupNavigation();

        if (savedInstanceState == null) {
            // Iniciar por defecto en la pantalla 1 (Escanear) siguiendo el flujo del prototipo
            loadFragment(new ScanFragment());
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_LAST_PAGE_ID, lastOpenedPageId);
    }

    private void setupNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (isProgrammaticNavigation) {
                return true;
            }
            int itemId = item.getItemId();
            Fragment selectedFragment = null;

            if (itemId == R.id.nav_scan) {
                selectedFragment = new ScanFragment();
            } else if (itemId == R.id.nav_editor) {
                selectedFragment = EditorFragment.newInstance(lastOpenedPageId);
            } else if (itemId == R.id.nav_library) {
                selectedFragment = new LibraryFragment();
            } else if (itemId == R.id.nav_backup) {
                selectedFragment = new BackupFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    public void navigateToEditor(String pageId) {
        this.lastOpenedPageId = pageId;
        selectBottomTabSilently(R.id.nav_editor);
        loadFragment(EditorFragment.newInstance(pageId));
    }

    public void navigateToLibrary() {
        selectBottomTabSilently(R.id.nav_library);
        loadFragment(new LibraryFragment());
    }

    private void selectBottomTabSilently(int menuItemId) {
        isProgrammaticNavigation = true;
        bottomNavigationView.setSelectedItemId(menuItemId);
        isProgrammaticNavigation = false;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
