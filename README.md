# Tu Biblioteca Física en Digital (Prototipo Android)

> **De una foto a texto editable, con subrayado por colores, anotaciones de estudio, herramientas de IA y respaldo automático.**

Aplicación móvil nativa para Android desarrollada en **Java** bajo principios de **Clean Architecture**, creada como prototipo funcional de la iniciativa de innovación **Tu biblioteca física en digital** (Uniempresarial). Permite a estudiantes, investigadores y lectores capturar páginas de libros físicos con la cámara o importarlas desde la galería, extraer texto editable offline mediante **Google ML Kit Text Recognition**, estudiar activamente sobre él y mantener todas sus anotaciones organizadas y respaldadas.

---

## Características Principales

La aplicación implementa el flujo completo de 4 pantallas definido en la investigación de mercado y el análisis del **Modelo Kano**:

1. **Escanear (Foto a Texto / OCR Real Offline)**
   - **Cámara en vivo con CameraX** integrada detrás del visor de encuadre personalizado (`ViewfinderView`) con guías punteadas y esquineros.
   - **Control real de Flash / Linterna** (`CameraControl.enableTorch` + `ImageCapture.FLASH_MODE_ON/OFF`) durante la vista previa y captura.
   - **Auto-recorte proporcional** del área encuadrada antes del reconocimiento óptico.
   - **Selección de imágenes desde Galería / Photo Picker** (`PickVisualMedia` / `GetContent`) con corrección de orientación EXIF y gestión de permisos en tiempo de ejecución según versión de Android (`CAMERA`, `READ_MEDIA_IMAGES` en Android 13+, `READ_EXTERNAL_STORAGE` en Android 8–12).
   - **Reconocimiento Óptico de Caracteres (OCR) offline** mediante **Google ML Kit Text Recognition** (modelo latino integrado en el dispositivo, sin requerir conexión a internet), con cálculo de confianza, detección de capítulo/página y detección de palabras dudosas.
   - **Modo Lote** para capturar y respaldar varias páginas seguidas en un mismo libro.

2. **Texto Editable, Subrayado y Estudio con IA**
   - Edición directa del texto digitalizado por ML Kit con auto-guardado inteligente (*debounce*) y persistencia en SQLite.
   - **Corrección en un toque** de palabras dudosas detectadas en el texto escaneado.
   - **Subrayado por colores** armonizados con la identidad visual (Ámbar, Arena y Azul suave).
   - **Anotaciones marginales** vinculadas a citas seleccionadas del texto, con creación y eliminación persistente.
   - **Resumen IA sobre lo subrayado** (y extracto automático sobre cualquier texto real escaneado) con opción de compartir.
   - **Lectura en voz alta (Text-to-Speech)** priorizando los fragmentos subrayados.
   - **Mapa Conceptual interactivo** (`ConceptMapView`) con nodos arrastrables generados a partir del contenido escaneado.

3. **Mi Biblioteca Digital**
   - Catálogo local persistente en **SQLite** con libros y contadores sincronizados de páginas, subrayados y notas.
   - **Búsqueda en tiempo real** sobre títulos, autores, categorías, texto digitalizado, subrayados y anotaciones.
   - Filtros interactivos por **Todos**, **Favoritos** y **Recientes**.

4. **Respaldo Automático y Confianza (Atributo Obligatorio #1 Kano)**
   - Interruptor de **Respaldo automático** al guardar cada página escaneada, subrayado o nota.
   - Botón de **Respaldo manual inmediato** con verificación de integridad criptográfica **SHA-256** (alineado con directrices ISO/IEC 27001:2022).
   - **Restauración en otro dispositivo** y **Exportación de notas y subrayados** en texto plano.
   - **Historial de versiones y auditoría** de sincronizaciones.

---

## Identidad Visual

La interfaz aplica estrictamente la paleta de colores oficial del folleto del proyecto:

| Rol | Color | Código HEX |
| :--- | :--- | :---: |
| **Primario (Encabezados, tipografía principal, tarjetas IA)** | Azul Marino Profundo | `#10264A` |
| **Acento / CTA (Botones principales, destacados, subrayado)** | Ámbar Dorado | `#F2A541` |
| **Superficie / Fondo (Lienzo cálido de lectura)** | Crema / Marfil Cálido | `#FBF6EA` |
| **Contenedores suaves / Badges** | Arena Suave | `#F7E8CC` |

---

## Arquitectura del Proyecto

```text
app/src/main/java/com/example/tu_biblioteca_fa/
├── MainActivity.java                  # Coordinador principal y navegación inferior (4 pantallas)
├── di/
│   └── ServiceLocator.java            # Inyección de dependencias sin acoplamiento
├── domain/
│   ├── model/                         # Entidades: Book, ScannedPage, Highlight, Note, BackupInfo, ConceptMapData...
│   ├── repository/                    # Interfaces de repositorio (ILibraryRepository, IBackupRepository, IOcrRepository)
│   └── usecase/                       # Casos de uso (OCR, Biblioteca, Subrayado, Notas, IA, Respaldo)
├── data/
│   ├── datasource/local/              # SQLite (LibraryDatabaseHelper, LibraryLocalDataSource, BackupLocalDataSource)
│   ├── datasource/ocr/                # IOcrEngine, MlKitOcrEngine (ML Kit offline) y SimulatedOcrEngine
│   ├── datasource/remote/             # MockCloudBackupService (validación SHA-256)
│   └── repository/                    # Implementaciones de repositorios
└── presentation/
    └── ui/
        ├── scan/                      # ScanFragment (CameraX, flash, galería, ML Kit), ViewfinderView, BitmapImageUtils
        ├── editor/                    # EditorFragment, ConceptMapView, NotesAdapter
        ├── library/                   # LibraryFragment, BooksAdapter
        └── backup/                    # BackupFragment, BackupHistoryAdapter
```

---

## Tecnologías Utilizadas

- **Lenguaje:** Java 11 (compatible con JDK 17–25)
- **Cámara y Medios:** AndroidX CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`), Photo Picker (`PickVisualMedia`) y `ExifInterface`
- **OCR Offline:** Google ML Kit Text Recognition (`com.google.mlkit:text-recognition:16.0.1`)
- **UI & Diseño:** Material Components 3 (`com.google.android.material`), ConstraintLayout, RecyclerView, Custom Views (`Canvas`)
- **Persistencia Local:** Android SQLite (`SQLiteOpenHelper` con integridad referencial `FOREIGN KEY`) + `SharedPreferences`
- **Audio:** Android `TextToSpeech` (TTS)
- **Sistema de Compilación:** Gradle Kotlin DSL (`build.gradle.kts`) con Version Catalog (`gradle/libs.versions.toml`)
- **Pruebas:** JUnit 4 (pruebas unitarias de dominio y analizadores OCR) y AndroidX Test / Espresso (prueba instrumentada real de ML Kit OCR + SQLite)

---

## Permisos Utilizados

| Permiso | Propósito | Alcance |
| :--- | :--- | :--- |
| `android.permission.CAMERA` | Vista previa en vivo, control de flash y captura de páginas físicas | Solicitado en tiempo de ejecución |
| `android.permission.READ_MEDIA_IMAGES` | Lectura de imágenes seleccionadas de la galería en Android 13+ (API 33+) | Solicitado en tiempo de ejecución |
| `android.permission.READ_EXTERNAL_STORAGE` | Lectura de imágenes de la galería en Android 8–12 (`maxSdkVersion="32"`) | Solicitado en tiempo de ejecución |
| `android.permission.INTERNET` | Sincronización de respaldo en la nube | Declarado en manifiesto |

---

## Requisitos Previos

- **Android Studio** reciente con soporte para AGP 9.5+ y Gradle 9.6.
- **Android SDK** instalado (Platform API 37 y Build Tools correspondientes; `minSdk = 26`).
- **JDK** configurado (el proyecto incluye `gradle/gradle-daemon-jvm.properties`).
- Dispositivo físico Android (API 26+) con cámara o Emulador Android (AVD).

---

## Instalación y Ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/Matcora/tu-biblioteca-fisica-en-digital-android.git
cd tu-biblioteca-fisica-en-digital-android
```

### 2. Abrir en Android Studio (Recomendado)

1. Abre **Android Studio** y selecciona **Open**.
2. Selecciona la carpeta raíz del repositorio clonado.
3. Espera a que finalice la sincronización de Gradle (Android Studio generará automáticamente `local.properties` con la ruta a tu Android SDK).
4. Selecciona un dispositivo físico o emulador y presiona **Run (`Shift + F10`)**.

### 3. Compilar y probar desde la terminal

En **Windows (PowerShell)**:

```powershell
# Compilar APK Debug
.\gradlew.bat assembleDebug

# Compilar APK Release (con optimización R8)
.\gradlew.bat assembleRelease

# Ejecutar pruebas unitarias
.\gradlew.bat testDebugUnitTest

# Ejecutar verificación Lint
.\gradlew.bat lintDebug

# Ejecutar pruebas instrumentadas (incluye OCR real con ML Kit en dispositivo/emulador)
.\gradlew.bat connectedDebugAndroidTest
```

En **Linux / macOS**:

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug
```

El APK de depuración se genera en:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Marco Legal y Privacidad

Diseñada para uso estrictamente personal y académico en cumplimiento de los lineamientos analizados en el proyecto:
- **Ley 23 de 1982** y **Ley 1915 de 2018** (Derechos de autor en Colombia).
- **Ley Estatutaria 1581 de 2012** (Protección de datos personales).
- Directrices de seguridad e integridad de la información basadas en **ISO/IEC 27001:2022**.

---

## Autores

Iniciativa de Innovación · **Uniempresarial**:
Andrés Mateo Boada Baquero · Daniel Alejandro Alfonso Cárdenas · Juan David Reyes Lazo · Juan Pablo Coba Perdomo · Santiago Tafur Casasbuenas · Juan Felipe Morales Ortiz · David Ospina Pinedos.
