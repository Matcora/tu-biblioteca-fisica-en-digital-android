# Tu Biblioteca Física en Digital (Prototipo Android)

> **De una foto a texto editable, con subrayado por colores, anotaciones de estudio, herramientas de IA y respaldo automático.**

Aplicación móvil nativa para Android desarrollada en **Java** bajo principios de **Clean Architecture**, creada como prototipo funcional de la iniciativa de innovación **Tu biblioteca física en digital** (Uniempresarial). Permite a estudiantes, investigadores y lectores digitalizar páginas de libros físicos, estudiar activamente sobre ellas y mantener todas sus anotaciones organizadas y respaldadas.

---

## Características Principales

La aplicación implementa el flujo completo de 4 pantallas definido en la investigación de mercado y el análisis del **Modelo Kano**:

1. **Escanear (Foto a Texto / OCR)**
   - Visor personalizado (`ViewfinderView`) con encuadre punteado y esquineros de guía.
   - Controles de **Auto-recorte**, **Flash**, **Galería** y **Modo Lote** para capturar múltiples páginas consecutivas.
   - Motor OCR local desacoplado (`SimulatedOcrEngine`) con cálculo de confianza, detección de palabras dudosas y funcionamiento sin conexión.

2. **Texto Editable, Subrayado y Estudio con IA**
   - Edición directa del texto digitalizado con auto-guardado inteligente (debounce) y persistencia en SQLite.
   - **Corrección en un toque** de palabras dudosas detectadas por el OCR (`investigac1ón → investigación`, `acci0n → acción`, `anal1tico → analítico`, `crecimient0 → crecimiento`).
   - **Subrayado por colores** armonizados con la identidad visual (Ámbar, Arena y Azul suave).
   - **Anotaciones marginales** vinculadas a citas seleccionadas del texto, con creación y eliminación persistente.
   - **Resumen IA sobre lo subrayado** con opción de compartir.
   - **Lectura en voz alta (Text-to-Speech)** priorizando los fragmentos subrayados.
   - **Mapa Conceptual interactivo** (`ConceptMapView`) con nodos arrastrables sobre lienzo táctil.

3. **Mi Biblioteca Digital**
   - Catálogo local persistente en **SQLite** con libros, contadores sincronizados de páginas, subrayados y notas.
   - **Búsqueda en tiempo real** sobre títulos, autores, categorías, texto digitalizado, subrayados y anotaciones.
   - Filtros interactivos por **Todos**, **Favoritos** y **Recientes**.

4. **Respaldo Automático y Confianza (Atributo Obligatorio #1 Kano)**
   - Interruptor de **Respaldo automático** al guardar cada página, subrayado o nota.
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
│   ├── datasource/ocr/                # IOcrEngine y SimulatedOcrEngine
│   ├── datasource/remote/             # MockCloudBackupService (validación SHA-256)
│   └── repository/                    # Implementaciones de repositorios
└── presentation/
    └── ui/
        ├── scan/                      # ScanFragment, ViewfinderView
        ├── editor/                    # EditorFragment, ConceptMapView, NotesAdapter
        ├── library/                   # LibraryFragment, BooksAdapter
        └── backup/                    # BackupFragment, BackupHistoryAdapter
```

---

## Tecnologías Utilizadas

- **Lenguaje:** Java 11 (compilación compatible con JDK 17–25)
- **UI & Diseño:** Material Components 3 (`com.google.android.material`), ConstraintLayout, RecyclerView, Custom Views (`Canvas`)
- **Persistencia Local:** Android SQLite (`SQLiteOpenHelper` con integridad referencial `FOREIGN KEY`) + `SharedPreferences`
- **Audio:** Android `TextToSpeech` (TTS)
- **Sistema de Compilación:** Gradle Kotlin DSL (`build.gradle.kts`) con Version Catalog (`gradle/libs.versions.toml`)
- **Pruebas:** JUnit 4 (pruebas unitarias de dominio y casos de uso) y AndroidX Test / Espresso (pruebas instrumentadas)

---

## Requisitos Previos

- **Android Studio** reciente con soporte para AGP 9.5+ y Gradle 9.6.
- **Android SDK** instalado (Platform API 37 y Build Tools correspondientes; `minSdk = 26`).
- **JDK** configurado (el proyecto incluye `gradle/gradle-daemon-jvm.properties` con soporte para descarga automática de toolchain).
- Dispositivo físico Android (API 26+) o Emulador Android (AVD).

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
4. Selecciona un emulador o dispositivo físico y presiona **Run (`Shift + F10`)**.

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

# Ejecutar pruebas instrumentadas (requiere emulador o dispositivo conectado)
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
